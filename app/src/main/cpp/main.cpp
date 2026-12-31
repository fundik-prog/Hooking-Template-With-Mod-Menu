#include <jni.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/mman.h>
#include <cstdio>
#include <cstdlib>
#include <cstring>

#define targetLibName "libil2cpp.so"

unsigned long getRawBase(const char *lib) {
    char line[1024];
    FILE *fp = fopen("/proc/self/maps", "r");
    if (!fp) return 0;
    unsigned long base = 0;
    while (fgets(line, sizeof(line), fp)) {
        if (strstr(line, lib)) {
            base = strtoul(line, NULL, 16);
            break;
        }
    }
    fclose(fp);
    return base;
}

bool patchMem(unsigned long addr, const void *data, size_t len) {
    if (!addr) return false;
    long page = sysconf(_SC_PAGESIZE);
    unsigned long pageStart = addr & ~(page - 1);
    size_t totalLen = ((addr + len) - pageStart + page - 1) & ~(page - 1);
    if (mprotect((void *)pageStart, totalLen, PROT_READ | PROT_WRITE | PROT_EXEC) == 0) {
        memcpy((void *)addr, data, len);
        __builtin___clear_cache((char *)addr, (char *)(addr + len));
        return true;
    }
    return false;
}

struct CheatPatch {
    unsigned long addr = 0;
    unsigned char orig[8] = {0};
    unsigned char mod[8] = {0};
    size_t size = 0;
    bool ready = false;

    void init(unsigned long a, const void *b, size_t s) {
        addr = a; size = s;
        if (addr) {
            memcpy(orig, (void *)addr, size);
            memcpy(mod, b, size);
            ready = true;
        }
    }
    bool enable() { return ready ? patchMem(addr, mod, size) : false; }
    bool disable() { return ready ? patchMem(addr, orig, size) : false; }
};

unsigned long rawBase = 0;
void (*CoinsFunc)(void *) = nullptr;

CheatPatch god1, god2, god3, god4, god5, god6;
CheatPatch creak1, creak2, creak3;
CheatPatch fps1;

void *hack_thread(void *) {
    do {
        sleep(1);
        rawBase = getRawBase(targetLibName);
    } while (!rawBase);

    sleep(2);
    const char *ret = "\xC0\x03\x5F\xD6";

    god1.init(rawBase + 0x98DA98, ret, 4);
    god2.init(rawBase + 0x98DAF4, ret, 4);
    god3.init(rawBase + 0x98DBD4, ret, 4);
    god4.init(rawBase + 0x98DC2C, ret, 4);
    god5.init(rawBase + 0x93249C, ret, 4);
    god6.init(rawBase + 0x96650C, ret, 4);

    creak1.init(rawBase + 0x9A581C, ret, 4);
    creak2.init(rawBase + 0x9A561C, ret, 4);
    creak3.init(rawBase + 0x915EF0, ret, 4);

    fps1.init(rawBase + 0xF7EA8C, ret, 4);

    CoinsFunc = (void (*)(void *))(rawBase + 0x946F04);
    return NULL;
}

extern "C" {
JNIEXPORT jboolean JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv *env, jclass clazz, jint id, jboolean enable) {
    bool ok = false;
    if (id == 0) {
        if (enable) { ok = god1.enable(); god2.enable(); god3.enable(); god4.enable(); god5.enable(); god6.enable(); }
        else { ok = god1.disable(); god2.disable(); god3.disable(); god4.disable(); god5.disable(); god6.disable(); }
    } else if (id == 1) {
        if (enable) { ok = creak1.enable(); creak2.enable(); creak3.enable(); }
        else { ok = creak1.disable(); creak2.disable(); creak3.disable(); }
    } else if (id == 2) {
        ok = enable ? fps1.enable() : fps1.disable();
    }
    return ok ? JNI_TRUE : JNI_FALSE;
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
