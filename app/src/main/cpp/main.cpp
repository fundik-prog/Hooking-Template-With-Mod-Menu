#include <jni.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/mman.h>
#include <cstdio>
#include <cstdlib>
#include <cstring>

#define targetLibName "libil2cpp.so"

unsigned long findLibrary(const char *library) {
    char buffer[1024] = {0};
    FILE *fp = fopen("/proc/self/maps", "rt");
    if (!fp) return 0;
    unsigned long address = 0;
    while (fgets(buffer, sizeof(buffer), fp)) {
        if (strstr(buffer, library)) {
            address = strtoul(buffer, NULL, 16);
            break;
        }
    }
    fclose(fp);
    return address;
}

void writeMem(unsigned long addr, const void *data, size_t size) {
    if (!addr) return;
    long page = sysconf(_SC_PAGESIZE);
    unsigned long start = addr & ~(page - 1);
    size_t len = ((addr + size) - start + page - 1) & ~(page - 1);
    if (mprotect((void *)start, len, PROT_READ | PROT_WRITE | PROT_EXEC) == 0) {
        memcpy((void *)addr, data, size);
        __builtin___clear_cache((char *)addr, (char *)(addr + size));
    }
}

struct PatchItem {
    unsigned long addr = 0;
    unsigned char orig[8] = {0};
    unsigned char patch[8] = {0};
    size_t len = 0;
    bool ok = false;

    void setup(unsigned long a, const void *b, size_t s) {
        addr = a; len = s;
        if (addr) {
            memcpy(orig, (void *)addr, len);
            memcpy(patch, b, len);
            ok = true;
        }
    }
    void on() { if (ok) writeMem(addr, patch, len); }
    void off() { if (ok) writeMem(addr, orig, len); }
};

unsigned long base = 0;
void (*CoinsFunc)(void *) = nullptr;
PatchItem g1, g2, g3, g4, g5, g6, c1, c2, c3, s1;

void *hack_thread(void *) {
    do {
        sleep(1);
        base = findLibrary(targetLibName);
    } while (!base);

    sleep(2);
    const char *ret = "\xC0\x03\x5F\xD6";

    g1.setup(base + 0x98DA98, ret, 4);
    g2.setup(base + 0x98DAF4, ret, 4);
    g3.setup(base + 0x98DBD4, ret, 4);
    g4.setup(base + 0x98DC2C, ret, 4);
    g5.setup(base + 0x93249C, ret, 4);
    g6.setup(base + 0x96650C, ret, 4);

    c1.setup(base + 0x9A581C, ret, 4);
    c2.setup(base + 0x9A561C, ret, 4);
    c3.setup(base + 0x915EF0, ret, 4);

    s1.setup(base + 0xF7EA8C, ret, 4);

    CoinsFunc = (void (*)(void *))(base + 0x946F04);
    return NULL;
}

extern "C" {
JNIEXPORT void JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv *env, jclass clazz, jint id, jboolean enable) {
    if (id == 0) {
        if (enable) { g1.on(); g2.on(); g3.on(); g4.on(); g5.on(); g6.on(); }
        else { g1.off(); g2.off(); g3.off(); g4.off(); g5.off(); g6.off(); }
    } else if (id == 1) {
        if (enable) { c1.on(); c2.on(); c3.on(); }
        else { c1.off(); c2.off(); c3.off(); }
    } else if (id == 2) {
        if (enable) s1.on(); else s1.off();
    }
}

JNIEXPORT void JNICALL
Java_com_fundik_MenuView_actionButton(JNIEnv *env, jclass clazz, jint actionId) {
    if (actionId == 2 && CoinsFunc) CoinsFunc(nullptr);
}
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
