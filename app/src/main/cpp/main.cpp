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

struct My_Patches {
    Patch *GodMode1, *GodMode2, *GodMode3;
    Patch *NoCreak;
    Patch *NoShadows;
} hexPatches;

void *hack_thread(void *) {
    do { sleep(1); } while (!utils::is_library_loaded(targetLibName));

    hexPatches.GodMode1 = Patch::Setup((void *) utils::get_absolute_address(0x989A98, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode2 = Patch::Setup((void *) utils::get_absolute_address(0x989AF4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.GodMode3 = Patch::Setup((void *) utils::get_absolute_address(0x989BD4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoCreak = Patch::Setup((void *) utils::get_absolute_address(0x9A161C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);
    hexPatches.NoShadows = Patch::Setup((void *) utils::get_absolute_address(0xF7AA8C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4);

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
