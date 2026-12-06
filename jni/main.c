#include <jni.h>
#include <stdlib.h>
#include <android/log.h>

/*
 * Boardwalk Reborn compatibility bridge.
 * Private Dalvik VM internals (libdvm.so/gDvm) do not exist on Android ART.
 * These tuning hooks are safe no-ops until a supported runtime replaces them.
 */
JNIEXPORT void JNICALL Java_net_zhuoweizhang_boardwalk_DalvikTweaks_nativeSetDefaultStackSize(JNIEnv *env,jclass clazz,jint size,jint androidBuild){(void)env;(void)clazz;(void)size;(void)androidBuild;}
JNIEXPORT void JNICALL Java_net_zhuoweizhang_boardwalk_DalvikTweaks_nativeSetHeapMaxFree(JNIEnv *env,jclass clazz,jlong size,jint androidBuild){(void)env;(void)clazz;(void)size;(void)androidBuild;}
JNIEXPORT void JNICALL Java_net_zhuoweizhang_boardwalk_DalvikTweaks_nativeSetHeapMinFree(JNIEnv *env,jclass clazz,jlong size,jint androidBuild){(void)env;(void)clazz;(void)size;(void)androidBuild;}
JNIEXPORT void JNICALL Java_net_zhuoweizhang_boardwalk_DalvikTweaks_crashTheLogger(JNIEnv *env,jclass clazz){(void)env;(void)clazz;__android_log_print(ANDROID_LOG_INFO,"BoardwalkReborn","Legacy logger crash hook disabled on ART.");}
JNIEXPORT void JNICALL Java_net_zhuoweizhang_boardwalk_DalvikTweaks_setenv(JNIEnv *env,jclass clazz,jstring nameStr,jstring valueStr,jboolean overwrite){
 (void)clazz;if(!nameStr||!valueStr)return;
 const char *name=(*env)->GetStringUTFChars(env,nameStr,NULL);
 const char *value=(*env)->GetStringUTFChars(env,valueStr,NULL);
 if(name&&value)setenv(name,value,overwrite?1:0);
 if(name)(*env)->ReleaseStringUTFChars(env,nameStr,name);
 if(value)(*env)->ReleaseStringUTFChars(env,valueStr,value);
}
