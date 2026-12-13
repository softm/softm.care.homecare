# 기관 상담 수신함 Release 검증 — 2026-12-14

- 버전: 1.0.13 (15), 패키지: net.softm.care.homecare
- 소스: b81c1afca4fc8373651d5376a0e3d01e5df0cedc, main
- GitHub Actions: https://github.com/softm/softm.care.homecare/actions/runs/49143445662
- 배포 APK SHA-256: ff510cfc8818b722272f997d20fabbcb982560274ea86979fd06b3ad2b1b8a6a
- 배포 AAB SHA-256: d8cfb484a71784c22f25745a4af27b1382312b11ad342e5daac0867b752d31cb
- 서명: 기존 공통 softm.keystore.jks, 파일 SHA-256 7d7a15b6659180f427528c3684d892902e157cbda88a4c0cd7588507c94ecf62
- APK/AAB 인증서 SHA-256: 8D:50:96:09:80:83:90:20:81:0E:91:D2:26:A8:1E:9D:B9:0B:26:36:0B:14:2D:00:0F:97:B2:DA:78:69:21:0E
- 과거 확인한 Play 업로드 인증서와 일치. 현재 Play 서명 화면의 복사/다운로드는 값을 반환하지 않았으나 AAB 업로드 및 서명 검증은 정상 수락됨. 키 변경 없음.

## 검증

전용 HomecareRelease_01a23594 / emulator-5652 / Android 14(API34), 720x1280. 다른 채팅 기기 사용 없음.

- 실제 GitHub 서명 Release APK 설치, 같은 서명의 초기 CI 산출물 위 최종 산출물 업데이트 설치 성공.
- 운영 홈, 기관 수신함, 담은기관의 정상 리다이렉트, 홈 복귀, pause/resume, AdMobNative/1 확인 PASS.
- 알림 권한 거부: 알림 미발생 PASS.
- 알림 허용: 일반 안내 알림 표시, 클릭 시 수신함 이동, 비공식 출처 차단 PASS.
- 여러 번 콜드 실행 성공. 네트워크 차단 시 공통 오프라인 안내 및 복구 후 재실행 확인.
- final-crash.log 비어 있음. 앱 프로세스 종료 기록은 테스트 종료/명시적인 force-stop에 의한 기록이며 앱 크래시/ANR 없음.
- 초기 에뮬레이터 System UI 지연으로 영향받은 운영 화면 검사는 화면 크기 조정 및 재시작 후 재검증.
- 초기 운영 화면 테스트는 care-saved.html의 정상 workspace=saved 리다이렉트 때문에 실패. 검사 조건 수정 후 최종 CI 산출물에서 PASS.
- CI lintRelease/assembleRelease/bundleRelease/assembleReleaseAndroidTest 성공.

검증 범위 제한: Google Play 재서명 설치본의 실제 이전 버전 업데이트·로그인 데이터 보존은 별도 검증하지 않음. 기관 인증 실계정의 새 상담 수신은 기존 웹/API 검증과 별도이며 이번 앱 검증은 알림 브리지와 공개/로그인 진입 화면까지 확인. 앱 종료 상태 원격 푸시 및 문자 발송은 이번 범위에 포함되지 않음.

## 웹/API 협업

다른 채팅의 배포 결과를 확인하고 해당 저장소를 재배포하지 않음.
- 웹 ba6780a, Pages 49141560571: 기관 수신함/알림 포함 운영 8개 파일 바이트 일치.
- API 01ed45e88bb468eeaba72d0cbacc8dd0abce8096, Actions 49141878205, 기존 상담 0005와 공유 0006 유지.
- 앱은 https://dolbomhannun.kr/ 운영 웹을 로드하며 별도 오프라인 웹 복제본은 없음.

## 배포

- Play에 검증한 동일 AAB 업로드 성공, 1.0.13 프로덕션 전체 출시 심사 전송 요청 완료.
- 검토 중인 변경사항에 1.0.13 전체 출시 시작 표시. 자동 빠른 검사 진행 중, 실제 공개 완료는 아님.
- 기존 Android 6 호환 코드2 유지. 기존 코드2의 AD_ID 미포함 경고만 이번 출시에서 무시하고 새 코드15의 AD_ID 권한 및 기존 광고 ID 선언 유지. 지원 기기 감소0.
- 난독화 파일 미첨부 경고: 기존 minifyEnabled false 유지.
- 다운로드센터 소스 91c1a3a, Pages 49143932033 성공: 공개 URL에서 재다운로드한 APK SHA-256이 검증 산출물과 일치.

증거: /Users/softm/workspace_data/homecare-release-15-20261214/
