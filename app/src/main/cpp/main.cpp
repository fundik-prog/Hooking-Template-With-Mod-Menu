#include <jni.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/mman.h>
#include <cstdio>
#include <cstdlib>
#include <cstring>

#define targetLibName "libil2cpp.so"

unsigned long findBase(const char *library, bool execOnly) {
    char buffer[1024] = {0};
    FILE *fp = fopen("/proc/self/maps", "rt");
    if (!fp) return 0;
    unsigned long result = 0;
    while (fgets(buffer, sizeof(buffer), fp)) {
        if (strstr(buffer, library)) {
            unsigned long start = 0, end = 0, offset = 0;
            char perms[8] = {0};
            if (sscanf(buffer, "%lx-%lx %7s %lx", &start, &end, perms, &offset) == 4) {
                if (!execOnly && offset == 0) {
                    result = start;
                    break;
                }
                if (execOnly && perms[2] == 'x') {
                    result = start - offset;
                    break;
                }
            }
        }
    }
    fclose(fp);
    return result;
}

bool writeMemory(unsigned long addr, const void *data, size_t size) {
    if (addr == 0) return false;
    long pageSize = sysconf(_SC_PAGESIZE);
    unsigned long pageStart = addr & ~(pageSize - 1);
    size_t protectLen = ((addr + size) - pageStart + pageSize - 1) & ~(pageSize - 1);
    if (mprotect((void *)pageStart, protectLen, PROT_READ | PROT_WRITE | PROT_EXEC) != 0) {
        return false;
    }
    memcpy((void *)addr, data, size);
    __builtin___clear_cache((char *)addr, (char *)(addr + size));
    return true;
}

struct SafePatch {
    unsigned long addr = 0;
    unsigned char orig[16] = {0};
    unsigned char patch[16] = {0};
    size_t len = 0;
    bool saved = false;

    void init(unsigned long address, const void *bytes, size_t size) {
        addr = address;
        len = size;
        if (addr != 0 && len <= sizeof(orig)) {
            memcpy(orig, (void *)addr, len);
            memcpy(patch, bytes, len);
            saved = true;
        }
    }
    void apply() { if (saved) writeMemory(addr, patch, len); }
    void reset() { if (saved) writeMemory(addr, orig, len); }
};

unsigned long rawBase = 0;
unsigned long execBase = 0;
void (*EscapeCoins_Func)(void *instance) = nullptr;

SafePatch pGod1, pGod2, pGod3, pGod4, pGod5, pGod6;
SafePatch pCreak1, pCreak2, pCreak3;
SafePatch pShadows;

void *hack_thread(void *) {
    do {
        sleep(1);
        rawBase = findBase(targetLibName, false);
        execBase = findBase(targetLibName, true);
    } while (rawBase == 0 || execBase == 0);

    sleep(2);

    const char *retArm64 = "\xC0\x03\x5F\xD6";

    // Патчи на исполняемый сегмент execBase
    pGod1.init(execBase + 0x98DA98, retArm64, 4);
    pGod2.init(execBase + 0x98DAF4, retArm64, 4);
    pGod3.init(execBase + 0x98DBD4, retArm64, 4);
    pGod4.init(execBase + 0x98DC2C, retArm64, 4);
    pGod5.init(execBase + 0x93249C, retArm64, 4);
    pGod6.init(execBase + 0x96650C, retArm64, 4);

    pCreak1.init(execBase + 0x9A581C, retArm64, 4);
    pCreak2.init(execBase + 0x9A561C, retArm64, 4);
    pCreak3.init(execBase + 0x915EF0, retArm64, 4);

    pShadows.init(execBase + 0xF7EA8C, retArm64, 4);

    // Монеты строго на rawBase (где они уже работали без вылетов!)
    EscapeCoins_Func = (void (*)(void *)) (rawBase + 0x946F04);

    return NULL;
}

extern "C" {
JNIEXPORT void JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv *env, jclass clazz, jint id, jboolean enable) {
    switch (id) {
        case 0:
            if (enable) { pGod1.apply(); pGod2.apply(); pGod3.apply(); pGod4.apply(); pGod5.apply(); pGod6.apply(); }
            else { pGod1.reset(); pGod2.reset(); pGod3.reset(); pGod4.reset(); pGod5.reset(); pGod6.reset(); }
            break;
        case 1:
            if (enable) { pCreak1.apply(); pCreak2.apply(); pCreak3.apply(); }
            else { pCreak1.reset(); pCreak2.reset(); pCreak3.reset(); }
            break;
        case 2:
            if (enable) { pShadows.apply(); }
            else { pShadows.reset(); }
            break;
    }
}

JNIEXPORT void JNICALL
Java_com_fundik_MenuView_actionButton(JNIEnv *env, jclass clazz, jint actionId) {
    if (actionId == 2 && EscapeCoins_Func != nullptr) {
        EscapeCoins_Func(nullptr);
    }
}
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
