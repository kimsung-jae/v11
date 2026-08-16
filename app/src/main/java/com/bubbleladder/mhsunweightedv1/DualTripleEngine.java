package com.bubbleladder.mhsunweightedv1;

import java.util.*;

/**
 * V1.7 + V1.9 합성 후 최종 삼치기 1세트를 만드는 엔진.
 *
 * 기본 결합:
 * - 두 엔진 제외픽 동일 -> 합의값 사용
 * - 불일치 -> V1.9 선택 학습길이 >=36 이면 V1.9, 아니면 V1.7
 *
 * 제3 판단기(재등장 위험):
 * - 두 엔진이 같은 제외픽에 합의했을 때만 작동
 * - 그 제외픽이 최근 3회에는 없고, 그 이전 7회 안에는 최소 1회 있었으면 재등장 위험으로 판단
 * - 최근 8회에서 다른 3개 중 가장 희소한 조합을 새 제외픽으로 사용
 * - 다음 결과는 절대 참조하지 않는다.
 */
public final class DualTripleEngine {
    private DualTripleEngine(){}

    public static final class Result {
        public int excludedCombo=0, baseExcludedCombo=0, judgeExcludedCombo=0;
        public String excludedLabel="-", finalLabel="-", source="-", detail="-", judgeDetail="-";
        public boolean agreement=false, judgeUsed=false;
        public double v17Rate=0.0, v19Rate=0.0;
        public int v19Window=0;
    }

    public static Result combine(TriPick80Engine.Result v17, AutoRange80Engine.Result v19, List<FlowCore.Result> history){
        Result r=new Result();
        int e17=(v17!=null&&valid(v17.excludedCombo))?v17.excludedCombo:0;
        int e19=(v19!=null&&valid(v19.excludedCombo))?v19.excludedCombo:0;
        r.v17Rate=v17==null?0.0:v17.validationRate;
        r.v19Rate=v19==null?0.0:v19.validationRate;
        r.v19Window=v19==null?0:v19.selectedWindow;

        if(e17>0 && e19>0 && e17==e19){
            r.baseExcludedCombo=e17;
            r.agreement=true;
            r.source="V1.7 + V1.9 합의";
        }else if(e17>0 && e19>0){
            if(r.v19Window>=36){r.baseExcludedCombo=e19;r.source="V1.9 AUTO-RANGE";}
            else{r.baseExcludedCombo=e17;r.source="V1.7";}
        }else if(e19>0){r.baseExcludedCombo=e19;r.source="V1.9 단독 보호";}
        else if(e17>0){r.baseExcludedCombo=e17;r.source="V1.7 단독 보호";}

        r.excludedCombo=r.baseExcludedCombo;

        // 제3 판단기는 '둘이 같은 제외픽에 합의'한 경우만 개입한다.
        if(r.agreement && valid(r.baseExcludedCombo)){
            int judge=judgeReappearance(history,r.baseExcludedCombo);
            if(valid(judge) && judge!=r.baseExcludedCombo){
                r.judgeUsed=true;
                r.judgeExcludedCombo=judge;
                r.excludedCombo=judge;
                r.source="제3 판단기 적용";
                r.judgeDetail="합의 제외 "+label(r.baseExcludedCombo)+" 재등장 위험 → 제외 "+label(judge)+"로 변경";
            }else{
                r.judgeDetail="제3 판단기 조건 없음 · 합의 제외 유지";
            }
        }else{
            r.judgeDetail="엔진 불일치 구간 · 기본 DUAL 규칙 사용";
        }

        r.excludedLabel=valid(r.excludedCombo)?FlowCore.COMBO[r.excludedCombo]:"-";
        r.finalLabel=includeLabel(r.excludedCombo);
        r.detail="V1.7 제외 "+label(e17)+" · V1.9 제외 "+label(e19)+
                " · V1.9 선택학습 "+r.v19Window+"회\n"+
                "기본 DUAL 제외 "+label(r.baseExcludedCombo)+
                (r.judgeUsed?" → 판단기 최종 제외 "+label(r.excludedCombo):" → 그대로 유지")+"\n"+
                r.judgeDetail+"\n최종 삼치기 1세트: "+r.finalLabel;
        return r;
    }

    /** 다음 결과를 보지 않는 재등장 위험 판단기. */
    static int judgeReappearance(List<FlowCore.Result> history,int agreedExcluded){
        if(history==null||history.size()<10||!valid(agreedExcluded))return agreedExcluded;
        int n=history.size();
        // history는 analyze()에서 시간순(과거->최신)으로 전달된다.
        boolean inLast3=false, inOlder7=false;
        for(int i=Math.max(0,n-3);i<n;i++)if(history.get(i).combo==agreedExcluded)inLast3=true;
        for(int i=Math.max(0,n-10);i<Math.max(0,n-3);i++)if(history.get(i).combo==agreedExcluded)inOlder7=true;
        if(inLast3||!inOlder7)return agreedExcluded;

        int[] cnt=new int[5];
        for(int i=Math.max(0,n-8);i<n;i++){int c=history.get(i).combo;if(valid(c))cnt[c]++;}
        int min=Integer.MAX_VALUE;
        for(int c=1;c<=4;c++)if(c!=agreedExcluded)min=Math.min(min,cnt[c]);
        List<Integer> candidates=new ArrayList<>();
        for(int c=1;c<=4;c++)if(c!=agreedExcluded&&cnt[c]==min)candidates.add(c);
        if(candidates.isEmpty())return agreedExcluded;
        int latest=history.get(n-1).combo;
        if(candidates.size()>1&&candidates.contains(latest))candidates.remove((Integer)latest);
        Collections.sort(candidates);
        return candidates.isEmpty()?agreedExcluded:candidates.get(0);
    }

    private static String includeLabel(int excluded){
        if(!valid(excluded))return "분석 대기";
        StringBuilder sb=new StringBuilder();
        for(int c=1;c<=4;c++)if(c!=excluded){if(sb.length()>0)sb.append(" · ");sb.append(FlowCore.COMBO[c]);}
        return sb.toString();
    }
    private static boolean valid(int c){return c>=1&&c<=4;}
    private static String label(int c){return valid(c)?FlowCore.COMBO[c]:"-";}
}
