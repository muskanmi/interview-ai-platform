package com.interviewai.interview.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.List;

/** The qualitative report written by the model; scores are computed locally. */
@Data
public class InterviewReportDTO {

    private Double averageScore;

    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> strengths;

    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> weaknesses;

    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> recommendations;

    private String overallSummary;

    private String hiringRecommendation;

    private String communicationLevel;

    private String technicalLevel;
}
