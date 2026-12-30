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

void *hack_thread(void *) {
    do { sleep(1); } while (!utils::is_library_loaded(targetLibName));
    sleep(5);
    Patch::Setup((void *) utils::get_absolute_address(0x989A98, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4)->Apply();
    Patch::Setup((void *) utils::get_absolute_address(0x989AF4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4)->Apply();
    Patch::Setup((void *) utils::get_absolute_address(0x989BD4, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4)->Apply();
    Patch::Setup((void *) utils::get_absolute_address(0x9A161C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4)->Apply();
    Patch::Setup((void *) utils::get_absolute_address(0x94B51C, targetLibName), (char *) "\x20\x00\x80\xD2\xC0\x03\x5F\xD6", 8)->Apply();
    Patch::Setup((void *) utils::get_absolute_address(0x94B3BC, targetLibName), (char *) "\x20\x00\x80\xD2\xC0\x03\x5F\xD6", 8)->Apply();
    Patch::Setup((void *) utils::get_absolute_address(0xF7AA8C, targetLibName), (char *) "\xC0\x03\x5F\xD6", 4)->Apply();
    return NULL;
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
