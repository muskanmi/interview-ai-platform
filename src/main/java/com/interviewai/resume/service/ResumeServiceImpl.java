package com.interviewai.resume.service;

import com.interviewai.ai.dto.JobMatchDTO;
import com.interviewai.ai.dto.ResumeAnalysisDTO;
import com.interviewai.ai.service.ResumeAiService;
import com.interviewai.common.error.BadRequestException;
import com.interviewai.common.error.ResourceNotFoundException;
import com.interviewai.interview.service.InterviewService;
import com.interviewai.resume.dto.ResumeParsedDto;
import com.interviewai.resume.dto.ResumeSummaryDTO;
import com.interviewai.resume.entity.Resume;
import com.interviewai.resume.repository.ResumeRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ResumeServiceImpl implements ResumeService {

    private static final Logger log = LoggerFactory.getLogger(ResumeServiceImpl.class);

    private static final int MAX_STORED_TEXT = 30_000;
    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    private final ResumeRepository resumeRepository;
    private final ResumeParserService resumeParserService;
    private final ResumeAiService resumeAiService;
    private final InterviewService interviewService;

    public ResumeServiceImpl(
            ResumeRepository resumeRepository,
            ResumeParserService resumeParserService,
            ResumeAiService resumeAiService,
            InterviewService interviewService) {

        this.resumeRepository = resumeRepository;
        this.resumeParserService = resumeParserService;
        this.resumeAiService = resumeAiService;
        this.interviewService = interviewService;
    }

    @Override
    public void deleteResume(Long userId, Long id) {
        Resume resume = resumeRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        interviewService.deleteInterviewsForResume(userId, id);
        resumeRepository.delete(resume);
    }

    @Override
    public void deleteAllResumes(Long userId) {
        resumeRepository.deleteAll(resumeRepository.findByUserIdOrderByUploadedAtDesc(userId));
    }

    @Override
    public Resume uploadResume(Long userId, MultipartFile file) {

        byte[] bytes = readPdfBytes(file);
        String text = extractText(bytes);

        ResumeParsedDto parsed = resumeParserService.parseResume(text);

        Double experience = null;

        try {
            experience = resumeAiService.calculateExperience(text);
        } catch (RuntimeException e) {
            // Experience is a nice-to-have; the upload still succeeds without it.
            log.warn("Could not calculate experience for an uploaded resume: {}", e.getMessage());
        }

        return resumeRepository.save(Resume.builder()
                .userId(userId)
                .fileName(file.getOriginalFilename())
                .candidateName(parsed.candidateName())
                .experience(experience)
                .email(parsed.email())
                .phone(parsed.phone())
                .resumeText(text)
                .uploadedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public ResumeAnalysisDTO analyzeResume(Long userId, Long id) {
        return resumeAiService.analyzeResume(requireResume(userId, id).getResumeText());
    }

    @Override
    public JobMatchDTO analyzeJobMatch(Long userId, Long id, String jobDescription) {
        return resumeAiService.analyzeJobMatch(requireResume(userId, id).getResumeText(), jobDescription);
    }

    @Override
    public List<ResumeSummaryDTO> listResumes(Long userId) {
        return resumeRepository.findByUserIdOrderByUploadedAtDesc(userId).stream()
                .map(resume -> new ResumeSummaryDTO(
                        resume.getId(),
                        resume.getFileName(),
                        resume.getCandidateName(),
                        resume.getExperience(),
                        resume.getUploadedAt()))
                .toList();
    }

    private Resume requireResume(Long userId, Long id) {
        return resumeRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
    }

    private static byte[] readPdfBytes(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please choose a PDF file to upload");
        }

        String name = file.getOriginalFilename();

        if (name == null || !name.toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("Only PDF resumes are supported");
        }

        byte[] bytes;

        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("The uploaded file could not be read");
        }

        // Check the real file signature instead of trusting the extension.
        if (bytes.length < PDF_MAGIC.length
                || !Arrays.equals(Arrays.copyOf(bytes, PDF_MAGIC.length), PDF_MAGIC)) {
            throw new BadRequestException("The uploaded file is not a valid PDF");
        }

        return bytes;
    }

    private static String extractText(byte[] pdfBytes) {

        String text;

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            text = new PDFTextStripper().getText(document);
        } catch (IOException e) {
            throw new BadRequestException(
                    "This PDF could not be read. It may be corrupted or password protected.");
        }

        // PostgreSQL cannot store NUL characters, which some PDFs contain.
        text = text.replace("\u0000", "").trim();

        if (text.isBlank()) {
            throw new BadRequestException(
                    "No readable text was found in this PDF. Scanned or image-only resumes are not supported.");
        }

        return text.length() > MAX_STORED_TEXT ? text.substring(0, MAX_STORED_TEXT) : text;
    }
}
