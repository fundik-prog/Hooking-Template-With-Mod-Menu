#include <jni.h>
#include <unistd.h>
#include <pthread.h>
#include <dlfcn.h>
#include <cstdio>
#include <cstdlib>
#include <cstring>

typedef void* (*il2cpp_domain_get_t)();
typedef void** (*il2cpp_domain_get_assemblies_t)(void* domain, size_t* size);
typedef void* (*il2cpp_assembly_get_image_t)(void* assembly);
typedef void* (*il2cpp_class_from_name_t)(void* image, const char* namespaze, const char* name);
typedef void* (*il2cpp_class_get_method_from_name_t)(void* klass, const char* name, int argsCount);
typedef void* (*il2cpp_class_get_type_t)(void* klass);
typedef void* (*il2cpp_type_get_object_t)(void* type);
typedef void* (*il2cpp_runtime_invoke_t)(void* method, void* obj, void** params, void** exc);
typedef void* (*il2cpp_string_new_t)(const char* str);

il2cpp_domain_get_t il2cpp_domain_get = nullptr;
il2cpp_domain_get_assemblies_t il2cpp_domain_get_assemblies = nullptr;
il2cpp_assembly_get_image_t il2cpp_assembly_get_image = nullptr;
il2cpp_class_from_name_t il2cpp_class_from_name = nullptr;
il2cpp_class_get_method_from_name_t il2cpp_class_get_method_from_name = nullptr;
il2cpp_class_get_type_t il2cpp_class_get_type = nullptr;
il2cpp_type_get_object_t il2cpp_type_get_object = nullptr;
il2cpp_runtime_invoke_t il2cpp_runtime_invoke = nullptr;
il2cpp_string_new_t il2cpp_string_new = nullptr;

void* findClass(const char* ns, const char* name) {
    if (!il2cpp_domain_get) return nullptr;
    void* domain = il2cpp_domain_get();
    size_t count = 0;
    void** assemblies = il2cpp_domain_get_assemblies(domain, &count);
    for (size_t i = 0; i < count; i++) {
        void* img = il2cpp_assembly_get_image(assemblies[i]);
        void* klass = il2cpp_class_from_name(img, ns, name);
        if (klass) return klass;
    }
    return nullptr;
}

void* findAliveObject(const char* className) {
    void* unityObjClass = findClass("UnityEngine", "Object");
    void* targetClass = findClass("", className);
    if (!unityObjClass || !targetClass) return nullptr;

    void* findMethod = il2cpp_class_get_method_from_name(unityObjClass, "FindObjectsOfType", 1);
    if (!findMethod) return nullptr;

    void* typeObj = il2cpp_type_get_object(il2cpp_class_get_type(targetClass));
    void* params[1] = { typeObj };
    void* exc = nullptr;
    void* arrayObj = il2cpp_runtime_invoke(findMethod, nullptr, params, &exc);
    if (!arrayObj || exc) return nullptr;

    // В Il2CppArray: длина по смещению 0x18, первый элемент по смещению 0x20
    int len = *(int*)((uintptr_t)arrayObj + 0x18);
    if (len <= 0) return nullptr;
    return *(void**)((uintptr_t)arrayObj + 0x20);
}

void invokeMethod(const char* className, const char* methodName, void** args = nullptr, int argCount = 0) {
    void* obj = findAliveObject(className);
    void* klass = findClass("", className);
    if (!obj || !klass) return;
    void* method = il2cpp_class_get_method_from_name(klass, methodName, argCount);
    if (!method) return;
    void* exc = nullptr;
    il2cpp_runtime_invoke(method, obj, args, &exc);
}

bool godMode = false;

void* hack_thread(void*) {
    void* handle = nullptr;
    while (!handle) {
        handle = dlopen("libil2cpp.so", RTLD_NOLOAD);
        sleep(1);
    }
    il2cpp_domain_get = (il2cpp_domain_get_t)dlsym(handle, "il2cpp_domain_get");
    il2cpp_domain_get_assemblies = (il2cpp_domain_get_assemblies_t)dlsym(handle, "il2cpp_domain_get_assemblies");
    il2cpp_assembly_get_image = (il2cpp_assembly_get_image_t)dlsym(handle, "il2cpp_assembly_get_image");
    il2cpp_class_from_name = (il2cpp_class_from_name_t)dlsym(handle, "il2cpp_class_from_name");
    il2cpp_class_get_method_from_name = (il2cpp_class_get_method_from_name_t)dlsym(handle, "il2cpp_class_get_method_from_name");
    il2cpp_class_get_type = (il2cpp_class_get_type_t)dlsym(handle, "il2cpp_class_get_type");
    il2cpp_type_get_object = (il2cpp_type_get_object_t)dlsym(handle, "il2cpp_type_get_object");
    il2cpp_runtime_invoke = (il2cpp_runtime_invoke_t)dlsym(handle, "il2cpp_runtime_invoke");
    il2cpp_string_new = (il2cpp_string_new_t)dlsym(handle, "il2cpp_string_new");

    while (true) {
        if (godMode) {
            // Безопасное отключение врагов через живой EnemyController (поле GrannyStuff по 0x18 и вызов DisableCaught)
            void* ec = findAliveObject("EnemyController");
            if (ec) {
                void* grannyGO = *(void**)((uintptr_t)ec + 0x18);
                void* goClass = findClass("UnityEngine", "GameObject");
                if (grannyGO && goClass) {
                    void* setActive = il2cpp_class_get_method_from_name(goClass, "SetActive", 1);
                    bool state = false;
                    void* p[1] = { &state };
                    void* exc = nullptr;
                    if (setActive) il2cpp_runtime_invoke(setActive, grannyGO, p, &exc);
                }
            }
        }
        usleep(400000);
    }
    return nullptr;
}

extern "C" {
JNIEXPORT jboolean JNICALL
Java_com_fundik_MenuView_toggleFeature(JNIEnv* env, jclass clazz, jint id, jboolean enable) {
    if (id == 0) godMode = enable;
    return JNI_TRUE;
}

JNIEXPORT void JNICALL
Java_com_fundik_MenuView_actionButton(JNIEnv* env, jclass clazz, jint actionId) {
    if (actionId == 1) invokeMethod("Escapes", "GoToMainMenu");
    else if (actionId == 2) invokeMethod("Escapes", "EscapeCoinsEarn");
    else if (actionId == 3) invokeMethod("Escapes", "EscapeCar");
    else if (actionId == 4) invokeMethod("Escapes", "EscapeCellar");
    else if (actionId == 5) invokeMethod("Escapes", "EscapeRobo");
    else if (actionId == 6) invokeMethod("Escapes", "EscapeDoor");
}

JNIEXPORT void JNICALL
Java_com_fundik_MenuView_giveItemByIndex(JNIEnv* env, jclass clazz, jint index) {
    void* inv = findAliveObject("Inventory");
    void* invClass = findClass("", "Inventory");
    if (!inv || !invClass || !il2cpp_runtime_invoke) return;

    // Поле public List<ItemDefs> ItemDefs; // 0x18
    void* listObj = *(void**)((uintptr_t)inv + 0x18);
    if (!listObj) return;
    // В C# List<T>: внутренний массив _items по смещению 0x10, размер _size по 0x18
    void* itemsArr = *(void**)((uintptr_t)listObj + 0x10);
    int size = *(int*)((uintptr_t)listObj + 0x18);
    if (!itemsArr || size <= 0) return;

    int idx = index % size;
    void* itemDef = *(void**)((uintptr_t)itemsArr + 0x20 + idx * sizeof(void*));
    if (!itemDef) return;

    // В ItemDefs: public string itemName; // 0x10
    void* itemNameStr = *(void**)((uintptr_t)itemDef + 0x10);
    if (!itemNameStr) return;

    void* pickupMethod = il2cpp_class_get_method_from_name(invClass, "PickupItem", 1);
    if (!pickupMethod) return;
    void* params[1] = { itemNameStr };
    void* exc = nullptr;
    il2cpp_runtime_invoke(pickupMethod, inv, params, &exc);
}
}

__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, hack_thread, NULL);
}
