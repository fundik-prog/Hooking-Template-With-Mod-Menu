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

#define targetLibName "libil2cpp.so"

void (*RestartGameFunc)(void *instance);

struct My_Patches {
    Patch *GodMode1, *GodMode2, *GodMode3;
    Patch *NoCreak;
    Patch *UnlockSkin;
    Patch *FreeShop;
    Patch *NoShadows;
} hexPatches;

void *hack_thread(void *) {
    do {
        sleep(1);
    } while (!utils::is_library_loaded(targetLibName));

    // Безопасные патчи Granny: Legacy 1.3.3 (без крашей DobbyHook)
    hexPatches.GodMode1 = Patch::Setup((void *) utils::get_absolute_address(0x989A98, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode2 = Patch::Setup((void *) utils::get_absolute_address(0x989AF4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode3 = Patch::Setup((void *) utils::get_absolute_address(0x989BD4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoCreak = Patch::Setup((void *) utils::get_absolute_address(0x9A161C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.UnlockSkin = Patch::Setup((void *) utils::get_absolute_address(0x94B51C, targetLibName), (char *) "\x20\x00\x80\xD2\xC0\x03\x5F\xD6", 8);
    hexPatches.FreeShop = Patch::Setup((void *) utils::get_absolute_address(0x94B3BC, targetLibName), (char *) "\x20\x00\x80\xD2\xC0\x03\x5F\xD6", 8);
    hexPatches.NoShadows = Patch::Setup((void *) utils::get_absolute_address(0xF7AA8C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);

    RestartGameFunc = (void (*)(void *)) utils::get_absolute_address(0x97C8DC, targetLibName);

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
            "2_Toggle_Открыть скины (в Shop)",
            "3_Toggle_Бесплатный автомат (Монеты не тратятся)",
            "4_Toggle_Boost FPS (Без теней)",
            "5_Toggle_Мгновенный Рестарт"
    };
    int Total_Feature = (sizeof features / sizeof features[0]);
    ret = (jobjectArray) env->NewObjectArray(Total_Feature, env->FindClass("java/lang/String"), env->NewStringUTF(""));
    for (int i = 0; i < Total_Feature; i++) env->SetObjectArrayElement(ret, i, env->NewStringUTF(features[i]));
    return ret;
}

JNIEXPORT void JNICALL
Java_com_dark_force_NativeLibrary_changeToggle(JNIEnv *env, jclass clazz, jint featNum) {
    static bool b0 = false, b1 = false, b2 = false, b3 = false, b4 = false;
    switch (featNum) {
        case 0:
            b0 = !b0;
            if (b0) { hexPatches.GodMode1->Apply(); hexPatches.GodMode2->Apply(); hexPatches.GodMode3->Apply(); }
            else { hexPatches.GodMode1->Reset(); hexPatches.GodMode2->Reset(); hexPatches.GodMode3->Reset(); }
            break;
        case 1:
            b1 = !b1;
            if (b1) hexPatches.NoCreak->Apply(); else hexPatches.NoCreak->Reset();
            break;
        case 2:
            b2 = !b2;
            if (b2) hexPatches.UnlockSkin->Apply(); else hexPatches.UnlockSkin->Reset();
            break;
        case 3:
            b3 = !b3;
            if (b3) hexPatches.FreeShop->Apply(); else hexPatches.FreeShop->Reset();
            break;
        case 4:
            b4 = !b4;
            if (b4) hexPatches.NoShadows->Apply(); else hexPatches.NoShadows->Reset();
            break;
        case 5:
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
