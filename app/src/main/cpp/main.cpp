#include <jni.h>
#include <android/log.h>
#include <unistd.h>
#include <pthread.h>
#include <cstdio>
#include <cstdlib>
#include <cstdint>
#include <cstring>

#ifndef LOGE
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "FundikMod", __VA_ARGS__)
#endif

#include "Includes/Utils.h"
#include "Patching/Patch.h"

#if __has_include("Dobby/include/dobby.h")
#include "Dobby/include/dobby.h"
#elif __has_include("Dobby/dobby.h")
#include "Dobby/dobby.h"
#else
extern "C" int DobbyHook(void *address, void *fake_func, void **out_origin_func);
#endif

#define targetLibName "libil2cpp.so"

void (*RestartGameFunc)(void *instance);
void (*UnlockTrophyFunc)(void *instance, int t);
void (*UnlockCertainSkinFunc)(void *instance, int id);
void (*EscapeCoinsEarnFunc)(void *instance);

bool unlockAllTrophiesAndOptions = false;
bool unlockAllSkins = false;
bool addCoinsTrigger = false;

struct My_Patches {
    Patch *GodMode1, *GodMode2, *GodMode3;
    Patch *NoCreak;
    Patch *NoShadows;
} hexPatches;

void (*old_MainMenuUpdate)(void *instance);
void MainMenuUpdate(void *instance) {
    if (instance != nullptr) {
        if (unlockAllTrophiesAndOptions && UnlockTrophyFunc != nullptr) {
            for (int i = 0; i < 20; i++) UnlockTrophyFunc(instance, i);
            unlockAllTrophiesAndOptions = false;
        }
        if (addCoinsTrigger && EscapeCoinsEarnFunc != nullptr) {
            for (int i = 0; i < 20; i++) EscapeCoinsEarnFunc(instance);
            addCoinsTrigger = false;
        }
    }
    old_MainMenuUpdate(instance);
}

void (*old_CapsuleUpdate)(void *instance);
void CapsuleUpdate(void *instance) {
    if (instance != nullptr && unlockAllSkins && UnlockCertainSkinFunc != nullptr) {
        for (int i = 0; i < 60; i++) UnlockCertainSkinFunc(instance, i);
        unlockAllSkins = false;
    }
    old_CapsuleUpdate(instance);
}

void *hack_thread(void *) {
    do {
        sleep(1);
    } while (!utils::is_library_loaded(targetLibName));

    hexPatches.GodMode1 = Patch::Setup((void *) utils::get_absolute_address(0x989A98, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode2 = Patch::Setup((void *) utils::get_absolute_address(0x989AF4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode3 = Patch::Setup((void *) utils::get_absolute_address(0x989BD4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoCreak = Patch::Setup((void *) utils::get_absolute_address(0x9A161C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoShadows = Patch::Setup((void *) utils::get_absolute_address(0xF7AA8C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);

    RestartGameFunc = (void (*)(void *)) utils::get_absolute_address(0x97C8DC, targetLibName);
    UnlockTrophyFunc = (void (*)(void *, int)) utils::get_absolute_address(0x973658, targetLibName);
    UnlockCertainSkinFunc = (void (*)(void *, int)) utils::get_absolute_address(0x94B51C, targetLibName);
    EscapeCoinsEarnFunc = (void (*)(void *)) utils::get_absolute_address(0x942F04, targetLibName);

    DobbyHook((void *) utils::get_absolute_address(0x973668, targetLibName), (void *) MainMenuUpdate, (void **) &old_MainMenuUpdate);
    DobbyHook((void *) utils::get_absolute_address(0x94B2A4, targetLibName), (void *) CapsuleUpdate, (void **) &old_CapsuleUpdate);

    return NULL;
}

extern "C" {
JNIEXPORT jobjectArray JNICALL
Java_com_dark_force_NativeLibrary_GetListFT(JNIEnv *env, jclass clazz) {
    jobjectArray ret;
    const char *features[] = {
            "Category_Fundik Mod | Granny: Legacy",
            "0_Toggle_Бессмертие (God Mode)",
            "1_Toggle_Без скрипа полов (No Creak)",
            "2_Toggle_Открыть все скины (в Shop)",
            "3_Toggle_Добавить много монет (в Меню)",
            "4_Toggle_Открыть все ачивки (в Меню)",
            "5_Toggle_Boost FPS (Без теней)",
            "6_Toggle_Мгновенный Рестарт"
    };
    int Total_Feature = (sizeof features / sizeof features[0]);
    ret = (jobjectArray) env->NewObjectArray(Total_Feature, env->FindClass("java/lang/String"), env->NewStringUTF(""));
    for (int i = 0; i < Total_Feature; i++) env->SetObjectArrayElement(ret, i, env->NewStringUTF(features[i]));
    return ret;
}

JNIEXPORT void JNICALL
Java_com_dark_force_NativeLibrary_changeToggle(JNIEnv *env, jclass clazz, jint featNum) {
    static bool b0 = false, b1 = false, b5 = false;
    switch (featNum) {
        case 0:
            b0 = !b0;
            if (b0) { hexPatches.GodMode1->Apply(); hexPatches.GodMode2->Apply(); hexPatches.GodMode3->Apply(); }
            else { hexPatches.GodMode1->Restore(); hexPatches.GodMode2->Restore(); hexPatches.GodMode3->Restore(); }
            break;
        case 1:
            b1 = !b1;
            if (b1) hexPatches.NoCreak->Apply(); else hexPatches.NoCreak->Restore();
            break;
        case 2:
            unlockAllSkins = true;
            break;
        case 3:
            addCoinsTrigger = true;
            break;
        case 4:
            unlockAllTrophiesAndOptions = true;
            break;
        case 5:
            b5 = !b5;
            if (b5) hexPatches.NoShadows->Apply(); else hexPatches.NoShadows->Restore();
            break;
        case 6:
            if (RestartGameFunc != nullptr) RestartGameFunc(nullptr);
            break;
    }
}
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
