# 보글사다리 DUAL-RANGE JUDGE V1.11

V1.7 삼치기80 BEST1 + V1.9 AUTO-RANGE80 합성 메인앱입니다.

## 최종 출력
화면에는 최종 제외 1개를 뺀 **삼치기 1세트(3개 조합)**만 크게 표시합니다.

예: `좌4홀` 제외 → `좌3짝 · 우3홀 · 우4짝`

## 결합 규칙
- V1.7 / V1.9 제외픽 동일: 합의값 사용
- 불일치: V1.9 선택 학습길이 36회 이상이면 V1.9, 미만이면 V1.7
- 합의 구간에서 재등장 위험 조건이 생기면 제3 판단기가 제한적으로 제외픽 변경

## 제3 판단기
- 합의 제외픽이 최근 3회에는 없음
- 그 이전 7회 안에는 최소 1회 있었음
- 조건 충족 시 최근 8회에서 다른 3개 중 가장 희소한 조합을 제외
- 미래 결과는 사용하지 않음

## Codespaces
```bash
bash 보글사다리_DUAL_RANGE_JUDGE_V1.11_원클릭.sh
```

Actions artifact: `BubbleDualRangeJudgeV111-debug-apk`

패키지: `com.bubbleladder.dualrangejudgev111`
