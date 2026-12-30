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

uintptr_t il2cppBase = 0;
void (*RestartP_Func)(void *instance) = nullptr;
void (*EscapeCoins_Func)(void *instance) = nullptr;

struct My_Patches {
    Patch *God1, *God2, *God3, *God4, *God5;
    Patch *NoCreak;
    Patch *NoShadows;
} hexPatches;

void *hack_thread(void *) {
    do {
        sleep(1);
        il2cppBase = findLibrary(targetLibName);
    } while (il2cppBase == 0);

    // Точные RVA адреса из dump.cs (Granny: Legacy 1.3.3)
    hexPatches.God1 = Patch::Setup((void *) (il2cppBase + 0x98DA98), (char *) "\xC0\x03\x5F\xD6", 4); // GrannyCaughtYou
    hexPatches.God2 = Patch::Setup((void *) (il2cppBase + 0x98DAF4), (char *) "\xC0\x03\x5F\xD6", 4); // GrannyCaughtYouBed
    hexPatches.God3 = Patch::Setup((void *) (il2cppBase + 0x98DBD4), (char *) "\xC0\x03\x5F\xD6", 4); // GrandpaCaughtYou
    hexPatches.God4 = Patch::Setup((void *) (il2cppBase + 0x98DC2C), (char *) "\xC0\x03\x5F\xD6", 4); // GrandpaCaughtYouBed
    hexPatches.God5 = Patch::Setup((void *) (il2cppBase + 0x93249C), (char *) "\xC0\x03\x5F\xD6", 4); // MomCaughtPlayer

    hexPatches.NoCreak = Patch::Setup((void *) (il2cppBase + 0x9A561C), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoShadows = Patch::Setup((void *) (il2cppBase + 0xF7EA8C), (char *) "\xC0\x03\x5F\xD6", 4);

    RestartP_Func = (void (*)(void *)) (il2cppBase + 0x9848DC);
    EscapeCoins_Func = (void (*)(void *)) (il2cppBase + 0x946F04);

    return NULL;
}

extern "C" {
JNIEXPORT void JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv *env, jclass clazz, jint id, jboolean enable) {
    switch (id) {
        case 0: // Бессмертие (God Mode)
            if (enable) {
                if (hexPatches.God1) hexPatches.God1->Apply();
                if (hexPatches.God2) hexPatches.God2->Apply();
                if (hexPatches.God3) hexPatches.God3->Apply();
                if (hexPatches.God4) hexPatches.God4->Apply();
                if (hexPatches.God5) hexPatches.God5->Apply();
            } else {
                if (hexPatches.God1) hexPatches.God1->Reset();
                if (hexPatches.God2) hexPatches.God2->Reset();
                if (hexPatches.God3) hexPatches.God3->Reset();
                if (hexPatches.God4) hexPatches.God4->Reset();
                if (hexPatches.God5) hexPatches.God5->Reset();
            }
            break;
        case 1: // Без скрипа полов
            if (enable) { if (hexPatches.NoCreak) hexPatches.NoCreak->Apply(); }
            else { if (hexPatches.NoCreak) hexPatches.NoCreak->Reset(); }
            break;
        case 2: // Boost FPS
            if (enable) { if (hexPatches.NoShadows) hexPatches.NoShadows->Apply(); }
            else { if (hexPatches.NoShadows) hexPatches.NoShadows->Reset(); }
            break;
    }
}

JNIEXPORT void JNICALL
Java_com_fundik_MenuView_actionButton(JNIEnv *env, jclass clazz, jint actionId) {
    if (actionId == 1 && RestartP_Func != nullptr) {
        RestartP_Func(nullptr);
    } else if (actionId == 2 && EscapeCoins_Func != nullptr) {
        EscapeCoins_Func(nullptr);
    }
}
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
