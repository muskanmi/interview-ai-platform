package com.interviewai.resume.service;

import com.interviewai.ai.dto.JobMatchDTO;
import com.interviewai.ai.dto.ResumeAnalysisDTO;
import com.interviewai.resume.dto.ResumeSummaryDTO;
import com.interviewai.resume.entity.Resume;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ResumeService {

    Resume uploadResume(Long userId, MultipartFile file);

    ResumeAnalysisDTO analyzeResume(Long userId, Long id);

    JobMatchDTO analyzeJobMatch(Long userId, Long id, String jobDescription);

    List<ResumeSummaryDTO> listResumes(Long userId);
}
