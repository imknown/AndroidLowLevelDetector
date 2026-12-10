# SDK 地址与版本判定笔记


判断 Beta 方式变了, 似乎得用 preview_sdk 3801.  
之前 通过反射 的方式, 似乎 走不通了.

---

## SDK Platform 和 Image 地址

- Android 13 Preview
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-Tiramisu_r04.zip
  - https://dl.google.com/android/repository/platform-Tiramisu_r04.zip
- Android 14 Preview
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-UpsideDownCake_r04.zip
  - https://dl.google.com/android/repository/platform-UpsideDownCake_r04.zip
- Android 15 Preview
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-VanillaIceCream_r04.zip
  - https://dl.google.com/android/repository/platform-VanillaIceCream_r04.zip
- Android 16.0 Preview
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-Baklava_r04.zip
  - https://dl.google.com/android/repository/platform-Baklava_r04.zip
- Android 16.0
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-36_r07.zip
  - https://dl.google.com/android/repository/platform-36_r07.zip
- Android 16.0-ext18
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-36-ext18_r01.zip
  - https://dl.google.com/android/repository/platform-36-ext18_r01.zip
- Android 16.1 Preview
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-36.0-Baklava_r01.zip
  - 未调查
- Android 16.1 Canary
  - 未调查
  - https://dl.google.com/android/repository/platform-36.0-CANARY_r03.zip
- Android 16.1
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-36.1_r04.zip
  - https://dl.google.com/android/repository/platform-36.1_r01.zip
- Android 16.0-ext19 Preview
  - 未调查
  - https://dl.google.com/android/repository/platform-36.0-Baklava-ext19_r01.zip
- Android 17.0 Beta
  - 未调查
  - 未调查
- Android 17
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-37.0_r08.zip
  - https://dl.google.com/android/repository/platform-37.0_r02.zip
- Android 17.1 Beta
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-ps16k-CinnamonBun_r01.zip
  - https://dl.google.com/android/repository/platform-CinnamonBun_r01.zip
- Android 17.1
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-ps16k-37.1_r09.zip
  - https://dl.google.com/android/repository/platform-37.1_r01.zip
- Android 17.2 Beta
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-ps16k-37.2-beta1_r01.zip
  - https://dl.google.com/android/repository/platform-37.2-beta1_r01.zip
- Android 17.2
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-ps16k-37.2_r07.zip
  - https://dl.google.com/android/repository/platform-37.2_r02.zip
- Android 18 Beta 1
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-ps16k-38.0-beta1_r01.zip
  - https://dl.google.com/android/repository/platform-38.0-beta1_r01.zip
- Android Canary
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-CANARY_r09.zip
  - https://dl.google.com/android/repository/sys-img/google_apis/x86_64-ps16k-canary-20261104_r18.zip
  - https://dl.google.com/android/repository/platform-canary-20261104_r18.zip

---

## 

```
// 15 Preview
// Build.VERSION.SDK_INT = 34
// Build.VERSION.SDK_INT_FULL = 3400000
// sdkFull = null
// Build.VERSION.RELEASE = 14
// Build.VERSION.CODENAME = VanillaIceCream

// 16.0 Preview
// Build.VERSION.SDK_INT = 35
// Build.VERSION.SDK_INT_FULL = 3500000
// sdkFull = "35.0"
// Build.VERSION.RELEASE = 15
// Build.VERSION.CODENAME = Baklava

// 16.1 Preview
// Build.VERSION.SDK_INT = 36
// Build.VERSION.SDK_INT_FULL = 3600000
// sdkFull = "36.0"
// Build.VERSION.RELEASE = 16
// Build.VERSION.CODENAME = Baklava
```

---

## 通过 Diff 判断 当前版本?

- b-beta2 > 36.0  
https://developer.android.com/sdk/api_diff/36-incr/changes

- 35 > 36.0  
https://developer.android.com/sdk/api_diff/36/changes

- b-1-beta1 > 36.1  
https://developer.android.com/sdk/api_diff/36.1-incr/changes

- 36 > 36.1  
https://developer.android.com/sdk/api_diff/36.1/changes

- c-beta2 > 37.0  
https://developer.android.com/sdk/api_diff/37-incr/changes

- 36.1 > 37.0  
https://developer.android.com/sdk/api_diff/37/changes

- c-1-beta5 > 37.1  
https://developer.android.com/sdk/api_diff/37.1-incr/changes

- 37.0 > 37.1  
https://developer.android.com/sdk/api_diff/37.1/changes

- c-2-beta3 > 37.2  
https://developer.android.com/sdk/api_diff/37.2-incr/changes

- 37.1 > 37.2  
https://developer.android.com/sdk/api_diff/37.2/changes

- 37.2 > d-beta1  
https://developer.android.com/sdk/api_diff/d-beta1/changes