#include <jni.h>
#include <cstdint>
#include <cstring>
#include <cstdio>
#include <mutex>
#include "cdiscord.h"

static Discord_Client client{};
static Discord_Activity activity{};
static bool initialized = false;
static std::mutex discordMutex;

static Discord_String makeString(const char* value) {
    Discord_String s{};
    s.ptr = (uint8_t*)value;
    s.size = strlen(value);
    return s;
}

extern "C" JNIEXPORT void JNICALL
Java_com_movtery_zalithlauncher_bridge_DiscordPresence_nativeStart(
        JNIEnv* env, jclass clazz, jstring version) {
    std::lock_guard<std::mutex> lock(discordMutex);

    if (initialized) return;

    const char* v = env->GetStringUTFChars(version, nullptr);
    Discord_Client_Init(&client);
    Discord_Client_SetApplicationId(&client, 1587007973002313893ULL);
    Discord_Client_Connect(&client);

    Discord_Activity_Init(&activity);
    Discord_Activity_SetName(&activity, makeString("Minecraft"));
    Discord_Activity_SetType(&activity, Discord_ActivityTypes_Playing);

    char details[128];
    snprintf(details, sizeof(details), "Playing Minecraft %s", v);
    Discord_String detailString = makeString(details);
    Discord_Activity_SetDetails(&activity, &detailString);

    Discord_String stateString = makeString("Doctor Craft Launcher");
    Discord_Activity_SetState(&activity, &stateString);

    Discord_Client_UpdateRichPresence(&client, &activity, nullptr, nullptr, nullptr);

    env->ReleaseStringUTFChars(version, v);
    initialized = true;
}

extern "C" JNIEXPORT void JNICALL
Java_com_movtery_zalithlauncher_bridge_DiscordPresence_nativeStop(
        JNIEnv*, jclass) {
    std::lock_guard<std::mutex> lock(discordMutex);
    if (!initialized) return;

    Discord_Client_ClearRichPresence(&client);
    Discord_Client_Disconnect(&client);
    Discord_Activity_Drop(&activity);
    Discord_Client_Drop(&client);
    initialized = false;
}
