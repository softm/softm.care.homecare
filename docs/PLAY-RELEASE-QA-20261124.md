# 돌봄한눈 Android 1.0.8 Release 검증 및 Play 제출 기록

검증일: 2026-11-24 (Asia/Seoul)

## 배포 대상

- 패키지: `net.softm.care.homecare`
- 버전: `1.0.8` (`versionCode 10`)
- SDK: `minSdk 24`, `targetSdk 36`, `compileSdk 36`
- 운영 URL: `https://dolbomhannun.kr/`
- 호환 URL: `https://homecare.designboard.net/`
- 프로덕션 출시율: 100%

## 서명과 산출물

- APK: `app/build/outputs/apk/release/app-release.apk`
  - SHA-256: `02e5591ddc0c5d01676915f9ead91140aa435687bbb758cb99a79856b454a565`
- AAB: `app/build/outputs/bundle/release/app-release.aab`
  - SHA-256: `191f843f73ab90a2bca526e6b77ef58fb5bfb1646eb39750681ad79729a1b3c3`
- 업로드 인증서 SHA-256: `8D:50:96:09:80:83:90:20:81:0E:91:D2:26:A8:1E:9D:B9:0B:26:36:0B:14:2D:00:0F:97:B2:DA:78:69:21:0E`
- Play 앱 서명 인증서 SHA-256: `9A:64:DC:6A:4C:86:FC:2D:36:D3:60:43:15:B4:70:06:D4:B0:60:1B:3E:4B:81:33:64:92:99:7B:56:2E:01:50`
- 공통 키스토어의 파일·비밀번호는 저장소와 문서에 포함하지 않았다.

## 빌드 검증

- `lintRelease`, `assembleRelease`, `bundleRelease` 성공
- 새 AAB의 Play Console 분석 결과: 최소 API 24, 타겟 SDK 36, 신규 설치 크기 5.91MB, 업데이트 크기 1.46MB
- R8/ProGuard 난독화를 사용하지 않아 가독화 파일이 없다는 경고만 확인했다.
- Android 6 호환을 위해 기존 `versionCode 2` 아티팩트를 함께 유지했으며, 지원 중단 기기는 전화·태블릿·TV·차량·Chromebook·XR 모두 0대로 확인했다.
- 구버전 아티팩트의 `AD_ID` 권한 누락 경고는 이번 출시에서 무시하도록 처리했다. 새 `versionCode 10` 매니페스트에는 `com.google.android.gms.permission.AD_ID`가 포함되어 있다.

## 실제 서명 Release 설치 검증

- 전용 에뮬레이터: `sdk_gphone64_arm64` (`emulator-5554`)
- OS: Android 14, API 34
- 설치 확인: `versionName=1.0.8`, `versionCode=10`, `minSdk=24`, `targetSdk=36`
- 새 설치 후 최초 실행과 반복 콜드 실행 확인
- 위치 권한 거부와 허용 흐름 확인
- 홈 이동·백그라운드 복귀 후 화면 유지 확인
- 운영 URL의 기관 지도·목록·돌봄 유형 선택 화면 표시 확인
- `https://dolbomhannun.kr/auth-callback.html?native=1` 앱 링크의 `MainActivity` 전달 확인
- 새 도메인과 호환 도메인 모두 Android App Links 검증 성공
- 실행 로그에서 앱 프로세스의 `FATAL EXCEPTION`, ANR 기록 없음
- AdMob 테스트 광고와 Native Ad Validator의 구현 오류 없음 안내 확인

실제 Play 서명본은 Google Play 검토·배포 전에는 내려받을 수 없어 로컬 업데이트 설치 검증을 수행하지 못했다. 로컬 검증은 공통 업로드 키로 서명한 Release APK의 새 설치 기준이며, Play 승인 후 실제 Play 서명본의 업데이트·데이터 보존은 별도로 확인해야 한다.

## 도메인 및 App Links

- GitHub Pages `main` 브랜치의 `CNAME`을 `dolbomhannun.kr`로 변경했다.
- `.well-known/assetlinks.json`에 Play 앱 서명 인증서와 업로드 인증서를 등록했다.
- GitHub Pages 빌드, HTTPS, 개인정보처리방침 페이지와 asset links 응답을 확인했다.
- 운영 반영 커밋: `804acb5fe`, `693cfb982`

## Play Console 제출

- 출시명: `1.0.8 새 로고·공식 도메인`
- 출시 노트: 새 로고, 공식 도메인, 로그인 복귀·앱 링크, 기관 찾기·맞춤 찾기·비교·가족 공유 기능 안내
- 새 512px 스토어 아이콘 업로드 및 AI 생성·수정 애셋 라벨 지정
- 스토어 설명의 개인정보처리방침 URL을 새 도메인으로 변경
- 개인정보처리방침 선언: `https://dolbomhannun.kr/privacy.html`
- 계정 삭제 안내: `https://dolbomhannun.kr/privacy.html#homecare-members`
- 일부·전체 데이터 삭제 안내: `https://dolbomhannun.kr/privacy.html#rights`
- 계정 생성 방식: 사용자 이름·비밀번호, OAuth
- 데이터 보안에 사진, 건강정보, 파일·문서 수집을 실제 기능에 맞게 추가했다.
- 2026-11-24에 프로덕션 출시와 스토어·정책 변경 5건을 Google 검토에 제출했다.
- Play Console 현재 상태: `검토 중인 변경사항`
- 관리형 게시: 사용 중지. 승인 후 자동 공개된다.

## 공개 후 추가 확인

- Play 공개 버전이 `1.0.8 (10)`인지 확인
- Play Store의 새 아이콘과 설명·개인정보 링크 확인
- 실제 Play 서명본 업데이트 설치 및 기존 앱 데이터 보존 확인
- 실제 기기에서 최초 실행, 권한 거부·허용, 콜드 실행, 백그라운드 복귀, App Links 재확인
- 공개 후 Android Vitals의 충돌·ANR·정책 경고 확인
