#include <jni.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/mman.h>
#include <cstdio>
#include <cstdlib>
#include <cstdint>
#include <cstring>

#define targetLibName "libil2cpp.so"

uintptr_t findExecBase(const char *library) {
    char buffer[1024] = {0};
    FILE *fp = fopen("/proc/self/maps", "rt");
    if (!fp) return 0;
    uintptr_t realBase = 0;
    while (fgets(buffer, sizeof(buffer), fp)) {
        if (strstr(buffer, library)) {
            uintptr_t start = 0, end = 0;
            unsigned long offset = 0;
            char perms[8] = {0};
            if (sscanf(buffer, "%lx-%lx %7s %lx", &start, &end, perms, &offset) == 4) {
                if (perms[2] == 'x') {
                    realBase = start - offset;
                    break;
                }
            }
        }
    }
    fclose(fp);
    return realBase;
}

bool writeMemory(uintptr_t addr, const void *data, size_t size) {
    if (addr == 0) return false;
    long pageSize = sysconf(_SC_PAGESIZE);
    uintptr_t pageStart = addr & ~(pageSize - 1);
    size_t protectLen = ((addr + size) - pageStart + pageSize - 1) & ~(pageSize - 1);
    if (mprotect((void *)pageStart, protectLen, PROT_READ | PROT_WRITE | PROT_EXEC) != 0) {
        return false;
    }
    memcpy((void *)addr, data, size);
    __builtin___clear_cache((char *)addr, (char *)(addr + size));
    return true;
}

struct SafePatch {
    uintptr_t addr = 0;
    uint8_t orig[16] = {0};
    uint8_t patch[16] = {0};
    size_t len = 0;
    bool saved = false;

    void init(uintptr_t address, const void *bytes, size_t size) {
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

uintptr_t il2cppBase = 0;
void (*EscapeCoins_Func)(void *instance) = nullptr;

SafePatch pGod1, pGod2, pGod3, pGod4, pGod5, pGod6;
SafePatch pCreak1, pCreak2, pCreak3;
SafePatch pShadows;

void *hack_thread(void *) {
    do {
        sleep(1);
        il2cppBase = findExecBase(targetLibName);
    } while (il2cppBase == 0);

    sleep(2);

    const char *retArm64 = "\xC0\x03\x5F\xD6"; // ARM64 RET

    // Бессмертие (все методы поимки и атаки с точным RVA)
    pGod1.init(il2cppBase + 0x98DA98, retArm64, 4); // GrannyCaughtYou
    pGod2.init(il2cppBase + 0x98DAF4, retArm64, 4); // GrannyCaughtYouBed
    pGod3.init(il2cppBase + 0x98DBD4, retArm64, 4); // GrandpaCaughtYou
    pGod4.init(il2cppBase + 0x98DC2C, retArm64, 4); // GrandpaCaughtYouBed
    pGod5.init(il2cppBase + 0x93249C, retArm64, 4); // MomCaughtPlayer
    pGod6.init(il2cppBase + 0x96650C, retArm64, 4); // GrannyAttacks

    // Без скрипа полов (TriggerCreakNoise.OnTriggerEnter и NoiseObject)
    pCreak1.init(il2cppBase + 0x9A581C, retArm64, 4);
    pCreak2.init(il2cppBase + 0x9A561C, retArm64, 4);
    pCreak3.init(il2cppBase + 0x915EF0, retArm64, 4);

    // Boost FPS (Без теней)
    pShadows.init(il2cppBase + 0xF7EA8C, retArm64, 4);

    EscapeCoins_Func = (void (*)(void *)) (il2cppBase + 0x946F04);

    return NULL;
}

extern "C" {
JNIEXPORT void JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv *env, jclass clazz, jint id, jboolean enable) {
    switch (id) {
        case 0: // Бессмертие
            if (enable) { pGod1.apply(); pGod2.apply(); pGod3.apply(); pGod4.apply(); pGod5.apply(); pGod6.apply(); }
            else { pGod1.reset(); pGod2.reset(); pGod3.reset(); pGod4.reset(); pGod5.reset(); pGod6.reset(); }
            break;
        case 1: // Без скрипа полов
            if (enable) { pCreak1.apply(); pCreak2.apply(); pCreak3.apply(); }
            else { pCreak1.reset(); pCreak2.reset(); pCreak3.reset(); }
            break;
        case 2: // Boost FPS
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
