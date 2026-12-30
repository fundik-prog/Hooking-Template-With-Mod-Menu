#include <jni.h>
#include <unistd.h>
#include <pthread.h>
#include <cstdio>
#include <cstdlib>
#include <cstdint>
#include <cstring>

#include "Patching/Patch.h"

#define targetLibName "libil2cpp.so"

uintptr_t findLibrary(const char *library) {
    char filename[0xFF] = {0}, buffer[1024] = {0};
    FILE *fp = NULL;
    uintptr_t address = 0;
    sprintf(filename, "/proc/self/maps");
    fp = fopen(filename, "rt");
    if (fp == NULL) return 0;
    while (fgets(buffer, sizeof(buffer), fp)) {
        if (strstr(buffer, library)) {
            address = (uintptr_t) strtoul(buffer, NULL, 16);
            break;
        }
    }
    fclose(fp);
    return address;
}

struct My_Patches {
    Patch *GodMode1, *GodMode2, *GodMode3;
    Patch *NoCreak;
    Patch *NoShadows;
} hexPatches;

void *hack_thread(void *) {
    uintptr_t base = 0;
    do {
        sleep(1);
        base = findLibrary(targetLibName);
    } while (base == 0);

    hexPatches.GodMode1 = Patch::Setup((void *) (base + 0x989A98), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode2 = Patch::Setup((void *) (base + 0x989AF4), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode3 = Patch::Setup((void *) (base + 0x989BD4), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoCreak = Patch::Setup((void *) (base + 0x9A161C), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoShadows = Patch::Setup((void *) (base + 0xF7AA8C), (char *) "\xC0\x03\x5F\xD6", 4);

    return NULL;
}

extern "C" {
JNIEXPORT void JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv *env, jclass clazz, jint id, jboolean enable) {
    switch (id) {
        case 0:
            if (enable) {
                if (hexPatches.GodMode1) hexPatches.GodMode1->Apply();
                if (hexPatches.GodMode2) hexPatches.GodMode2->Apply();
                if (hexPatches.GodMode3) hexPatches.GodMode3->Apply();
            } else {
                if (hexPatches.GodMode1) hexPatches.GodMode1->Reset();
                if (hexPatches.GodMode2) hexPatches.GodMode2->Reset();
                if (hexPatches.GodMode3) hexPatches.GodMode3->Reset();
            }
            break;
        case 1:
            if (enable) { if (hexPatches.NoCreak) hexPatches.NoCreak->Apply(); }
            else { if (hexPatches.NoCreak) hexPatches.NoCreak->Reset(); }
            break;
        case 2:
            if (enable) { if (hexPatches.NoShadows) hexPatches.NoShadows->Apply(); }
            else { if (hexPatches.NoShadows) hexPatches.NoShadows->Reset(); }
            break;
    }
}
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
