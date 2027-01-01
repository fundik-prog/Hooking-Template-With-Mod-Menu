#include <jni.h>
#include <unistd.h>
#include <pthread.h>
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

unsigned long rawBase = 0;
bool godModeActive = false;

void (*MainMenuFunc)(void *) = nullptr;
void (*CoinsFunc)(void *) = nullptr;
void (*EscapeCarFunc)(void *) = nullptr;
void (*EscapeCellarFunc)(void *) = nullptr;
void (*EscapeRoboFunc)(void *) = nullptr;
void (*DisableCaughtFunc)(void *) = nullptr;

void *hack_thread(void *) {
    do {
        sleep(1);
        rawBase = getRawBase(targetLibName);
    } while (!rawBase);

    sleep(2);
    MainMenuFunc = (void (*)(void *))(rawBase + 0x980848);
    CoinsFunc = (void (*)(void *))(rawBase + 0x946F04);
    EscapeCarFunc = (void (*)(void *))(rawBase + 0x9474B8);
    EscapeCellarFunc = (void (*)(void *))(rawBase + 0x94865C);
    EscapeRoboFunc = (void (*)(void *))(rawBase + 0x9493D8);
    DisableCaughtFunc = (void (*)(void *))(rawBase + 0x916504);

    while (true) {
        if (godModeActive && DisableCaughtFunc) DisableCaughtFunc(nullptr);
        usleep(300000);
    }
    return NULL;
}

extern "C" {
JNIEXPORT jboolean JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv *env, jclass clazz, jint id, jboolean enable) {
    if (id == 0) {
        godModeActive = enable;
        if (enable && DisableCaughtFunc) DisableCaughtFunc(nullptr);
    }
    return JNI_TRUE;
}

JNIEXPORT void JNICALL
Java_com_fundik_MenuView_actionButton(JNIEnv *env, jclass clazz, jint actionId) {
    if (actionId == 1 && MainMenuFunc) MainMenuFunc(nullptr);
    else if (actionId == 2 && CoinsFunc) CoinsFunc(nullptr);
    else if (actionId == 3 && EscapeCarFunc) EscapeCarFunc(nullptr);
    else if (actionId == 4 && EscapeCellarFunc) EscapeCellarFunc(nullptr);
    else if (actionId == 5 && EscapeRoboFunc) EscapeRoboFunc(nullptr);
}
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
