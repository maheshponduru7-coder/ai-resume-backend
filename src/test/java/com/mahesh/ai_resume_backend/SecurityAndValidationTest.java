package com.mahesh.ai_resume_backend;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.TestExecutionListeners.MergeMode;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.web.ServletTestExecutionListener;
import org.springframework.test.web.servlet.MockMvc;

import com.mahesh.ai_resume_backend.controller.AuthController;
import com.mahesh.ai_resume_backend.controller.ResumeController;
import com.mahesh.ai_resume_backend.controller.TestController;
import com.mahesh.ai_resume_backend.exception.GlobalExceptionHandler;
import com.mahesh.ai_resume_backend.model.Resume;
import com.mahesh.ai_resume_backend.model.User;
import com.mahesh.ai_resume_backend.repository.ResumeRepository;
import com.mahesh.ai_resume_backend.repository.UserRepository;
import com.mahesh.ai_resume_backend.security.AuthEntryPointJwt;
import com.mahesh.ai_resume_backend.security.CustomUserDetailsService;
import com.mahesh.ai_resume_backend.security.JwtAuthenticationFilter;
import com.mahesh.ai_resume_backend.security.JwtUtils;
import com.mahesh.ai_resume_backend.security.SecurityConfig;
import com.mahesh.ai_resume_backend.security.UserPrincipal;
import com.mahesh.ai_resume_backend.service.AtsService;
import com.mahesh.ai_resume_backend.service.JobMatchingService;
import com.mahesh.ai_resume_backend.service.JobRecommendationService;
import com.mahesh.ai_resume_backend.service.ResumeCompareService;
import com.mahesh.ai_resume_backend.service.ResumeImprovementService;
import com.mahesh.ai_resume_backend.service.SkillGapService;
import com.mahesh.ai_resume_backend.service.SkillService;
import com.mahesh.ai_resume_backend.util.FileValidationUtils;

@WebMvcTest(controllers = { AuthController.class, ResumeController.class, TestController.class })
@Import({
    SecurityConfig.class,
    JwtAuthenticationFilter.class,
    AuthEntryPointJwt.class,
    JwtUtils.class,
    CustomUserDetailsService.class,
    GlobalExceptionHandler.class,
    SkillService.class,
    JobMatchingService.class,
    AtsService.class,
    ResumeImprovementService.class,
    ResumeCompareService.class,
    JobRecommendationService.class,
    SkillGapService.class,
    SecurityAndValidationTest.InMemoryRepositoryConfig.class
})
@TestPropertySource(properties = {
    "jwt.secret=audit_test_jwt_secret_key_with_sufficient_entropy_2026",
    "jwt.expiration-ms=3600000",
    "app.cors.allowed-origins=http://localhost:5173"
})
@TestExecutionListeners(
    listeners = {
        ServletTestExecutionListener.class,
        DependencyInjectionTestExecutionListener.class
    },
    mergeMode = MergeMode.REPLACE_DEFAULTS
)
class SecurityAndValidationTest {

    @TestConfiguration
    static class InMemoryRepositoryConfig {
        static final Map<Long, User> USERS = new ConcurrentHashMap<>();
        static final Map<Long, Resume> RESUMES = new ConcurrentHashMap<>();
        static final AtomicLong USER_SEQ = new AtomicLong(10);
        static final AtomicLong RESUME_SEQ = new AtomicLong(100);

        @Bean
        UserRepository userRepository() {
            return (UserRepository) Proxy.newProxyInstance(
                    UserRepository.class.getClassLoader(),
                    new Class<?>[] { UserRepository.class },
                    (proxy, method, args) -> switch (method.getName()) {
                        case "findById" -> Optional.ofNullable(USERS.get((Long) args[0]));
                        case "findByEmailIgnoreCase" -> USERS.values().stream()
                                .filter(u -> u.getEmail().equalsIgnoreCase((String) args[0]))
                                .findFirst();
                        case "findByUsernameIgnoreCase" -> USERS.values().stream()
                                .filter(u -> u.getUsername().equalsIgnoreCase((String) args[0]))
                                .findFirst();
                        case "findByUsernameIgnoreCaseOrEmailIgnoreCase" -> USERS.values().stream()
                                .filter(u -> u.getUsername().equalsIgnoreCase((String) args[0])
                                        || u.getEmail().equalsIgnoreCase((String) args[1]))
                                .findFirst();
                        case "existsByEmailIgnoreCase" -> USERS.values().stream()
                                .anyMatch(u -> u.getEmail().equalsIgnoreCase((String) args[0]));
                        case "existsByUsernameIgnoreCase" -> USERS.values().stream()
                                .anyMatch(u -> u.getUsername().equalsIgnoreCase((String) args[0]));
                        case "save" -> {
                            User u = (User) args[0];
                            if (u.getId() == null) {
                                u.setId(USER_SEQ.incrementAndGet());
                            }
                            if (u.getCreatedAt() == null) {
                                u.setCreatedAt(LocalDateTime.now());
                            }
                            USERS.put(u.getId(), u);
                            yield u;
                        }
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        case "toString" -> "InMemoryUserRepository";
                        default -> throw new UnsupportedOperationException("Unmocked UserRepository method: " + method.getName());
                    });
        }

        @Bean
        ResumeRepository resumeRepository() {
            return (ResumeRepository) Proxy.newProxyInstance(
                    ResumeRepository.class.getClassLoader(),
                    new Class<?>[] { ResumeRepository.class },
                    (proxy, method, args) -> switch (method.getName()) {
                        case "findByUserIdOrderByIdDesc" -> RESUMES.values().stream()
                                .filter(r -> r.getUser() != null && r.getUser().getId().equals(args[0]))
                                .sorted(Comparator.comparing(Resume::getId).reversed())
                                .toList();
                        case "findByUserIdAndResumeNameIgnoreCaseOrderByIdAsc" -> RESUMES.values().stream()
                                .filter(r -> r.getUser() != null
                                        && r.getUser().getId().equals(args[0])
                                        && r.getResumeName() != null
                                        && r.getResumeName().equalsIgnoreCase((String) args[1]))
                                .sorted(Comparator.comparing(Resume::getId))
                                .toList();
                        case "findByIdAndUserId" -> Optional.ofNullable(RESUMES.get((Long) args[0]))
                                .filter(r -> r.getUser() != null && r.getUser().getId().equals(args[1]));
                        case "findById" -> Optional.ofNullable(RESUMES.get((Long) args[0]));
                        case "save" -> {
                            Resume r = (Resume) args[0];
                            if (r.getId() == null) {
                                r.setId(RESUME_SEQ.incrementAndGet());
                            }
                            if (r.getCreatedAt() == null) {
                                r.setCreatedAt(LocalDateTime.now());
                            }
                            RESUMES.put(r.getId(), r);
                            yield r;
                        }
                        case "delete" -> {
                            Resume r = (Resume) args[0];
                            if (r != null && r.getId() != null) {
                                RESUMES.remove(r.getId());
                            }
                            yield null;
                        }
                        case "deleteAll" -> {
                            @SuppressWarnings("unchecked")
                            Iterable<Resume> items = (Iterable<Resume>) args[0];
                            List<Long> ids = new ArrayList<>();
                            for (Resume item : items) {
                                if (item.getId() != null) {
                                    ids.add(item.getId());
                                }
                            }
                            ids.forEach(RESUMES::remove);
                            yield null;
                        }
                        case "hashCode" -> System.identityHashCode(proxy);
                        case "equals" -> proxy == args[0];
                        case "toString" -> "InMemoryResumeRepository";
                        default -> throw new UnsupportedOperationException("Unmocked ResumeRepository method: " + method.getName());
                    });
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User alice;
    private User bob;
    private String aliceToken;
    private String bobToken;

    @BeforeEach
    void setUp() {
        InMemoryRepositoryConfig.USERS.clear();
        InMemoryRepositoryConfig.RESUMES.clear();

        alice = new User("alice", "alice@example.com", passwordEncoder.encode("AlicePass123"), "ROLE_USER");
        alice.setId(1L);
        alice.setCreatedAt(LocalDateTime.now());
        InMemoryRepositoryConfig.USERS.put(1L, alice);

        bob = new User("bob", "bob@example.com", passwordEncoder.encode("BobPass123"), "ROLE_USER");
        bob.setId(2L);
        bob.setCreatedAt(LocalDateTime.now());
        InMemoryRepositoryConfig.USERS.put(2L, bob);

        Resume aliceResume = new Resume("alice_cv.pdf", "Java, Spring Boot", alice);
        aliceResume.setId(10L);
        aliceResume.setAtsScore(82);
        aliceResume.setMatchPercentage(78);
        aliceResume.setCreatedAt(LocalDateTime.now());
        InMemoryRepositoryConfig.RESUMES.put(10L, aliceResume);

        Resume bobResume = new Resume("bob_secret_cv.pdf", "Python, AWS, Docker", bob);
        bobResume.setId(99L);
        bobResume.setAtsScore(91);
        bobResume.setMatchPercentage(88);
        bobResume.setCreatedAt(LocalDateTime.now());
        InMemoryRepositoryConfig.RESUMES.put(99L, bobResume);

        aliceToken = jwtUtils.generateToken(UserPrincipal.create(alice));
        bobToken = jwtUtils.generateToken(UserPrincipal.create(bob));
    }

    @Test
    void protectedEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));

        mockMvc.perform(get("/api/resume/history"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/resume/analytics"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/resume/builder/10"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/resume/10"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/resume/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeName\":\"resume.pdf\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/resume/builder/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeName\":\"draft.pdf\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicAnalysisEndpointsWorkWithoutTokenWhenValid() throws Exception {
        mockMvc.perform(get("/api/test"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"));

        mockMvc.perform(post("/api/resume/ats-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeText\":\"Alex Mercer\\nalex@example.com\\nSKILLS\\nJava, Spring Boot, MySQL\\nEXPERIENCE\\nEngineered scalable REST APIs\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").exists());
    }

    @Test
    void rejectsTamperedOrMismatchedUserIdToken() throws Exception {
        mockMvc.perform(get("/api/resume/history")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());

        UserPrincipal mismatchedIdPrincipal = new UserPrincipal(
                999L,
                "alice",
                "alice@example.com",
                "pw",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        String mismatchedToken = jwtUtils.generateToken(mismatchedIdPrincipal);

        mockMvc.perform(get("/api/resume/history")
                        .header("Authorization", "Bearer " + mismatchedToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void enforcesStrictUserDataIsolationAgainstIdorAndMassAssignment() throws Exception {
        // Alice cannot read Bob's resume draft (id = 99)
        mockMvc.perform(get("/api/resume/builder/99")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound());

        // Alice can read her own resume (id = 10)
        mockMvc.perform(get("/api/resume/builder/10")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.userId").value(1));

        // Alice cannot delete Bob's resume (id = 99)
        mockMvc.perform(delete("/api/resume/99")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isNotFound());
        assertNotNull(InMemoryRepositoryConfig.RESUMES.get(99L));

        // Alice cannot overwrite Bob's draft via /api/resume/builder/save with id = 99
        mockMvc.perform(post("/api/resume/builder/save")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"resumeName\":\"Hijacked\",\"skills\":\"Malware\"}"))
                .andExpect(status().isNotFound());
        assertEquals("bob_secret_cv.pdf", InMemoryRepositoryConfig.RESUMES.get(99L).getResumeName());

        // Alice spoofing id = 99 on /api/resume/save does NOT overwrite Bob's row 99
        mockMvc.perform(post("/api/resume/save")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":99,\"resumeName\":\"../../my_resume.pdf\",\"skills\":\"Java, SQL\",\"atsScore\":85}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeName").value("my_resume.pdf"))
                .andExpect(jsonPath("$.userId").value(1));
        assertEquals("bob_secret_cv.pdf", InMemoryRepositoryConfig.RESUMES.get(99L).getResumeName());
        assertEquals(2L, InMemoryRepositoryConfig.RESUMES.get(99L).getUser().getId());

        // History and analytics only include Alice's resumes, never Bob's
        mockMvc.perform(get("/api/resume/history")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.id == 99)]").isEmpty());

        mockMvc.perform(get("/api/resume/analytics")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalResumesAnalyzed").value(2));

        // Recommend jobs & skill gap reject cross-user resumeId access
        mockMvc.perform(post("/api/resume/recommend-jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeId\":99}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/resume/recommend-jobs")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeId\":99}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/resume/skill-gap")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeId\":10,\"targetRole\":\"Java Developer\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void validatesSignupLoginAndSensitiveFieldsNotExposed() throws Exception {
        // Invalid signup triggers Jakarta Bean Validation (400 + fieldErrors)
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ab\",\"email\":\"not-an-email\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        // Valid signup hashes password with BCrypt and does not expose password
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"charlie_dev\",\"email\":\"charlie@example.com\",\"password\":\"StrongPass99\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        User savedCharlie = InMemoryRepositoryConfig.USERS.values().stream()
                .filter(u -> "charlie_dev".equals(u.getUsername()))
                .findFirst()
                .orElseThrow();
        assertTrue(savedCharlie.getPassword().startsWith("$2"));
        assertTrue(passwordEncoder.matches("StrongPass99", savedCharlie.getPassword()));

        // /api/auth/me never returns password field
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(header().string("Content-Type", containsString("application/json")));

        // Wrong login credentials return 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"alice\",\"password\":\"wrongpassword\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid username/email or password"));
    }

    @Test
    void handlesInvalidInputsMalformedJsonAndOutOfRangeValues() throws Exception {
        // Empty /api/resume/analyze returns 400 (not 500 NPE)
        mockMvc.perform(post("/api/resume/analyze")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("   "))
                .andExpect(status().isBadRequest());

        // Blank jobDescription on /api/resume/match returns 400
        mockMvc.perform(post("/api/resume/match")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeText\":\"Java Developer\",\"jobDescription\":\"\"}"))
                .andExpect(status().isBadRequest());

        // Out-of-bounds score on /api/resume/save returns 400
        mockMvc.perform(post("/api/resume/save")
                        .header("Authorization", "Bearer " + aliceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeName\":\"cv.pdf\",\"atsScore\":150}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.atsScore").exists());

        // Malformed JSON returns clean 400 JSON
        mockMvc.perform(post("/api/resume/ats-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or unreadable JSON request payload."));

        // Invalid path variable type and negative ID return 400
        mockMvc.perform(delete("/api/resume/not-a-number")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/resume/-5")
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void enforcesSafeCorsPolicy() throws Exception {
        mockMvc.perform(options("/api/resume/ats-check")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(options("/api/resume/ats-check")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"))
                .andExpect(header().string("Vary", containsString("Origin")));
    }

    @Test
    void validatesPdfUploadsForTypeSignatureAndSize() throws Exception {
        byte[] validPdfBytes = "%PDF-1.4\n%Valid resume test content".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile validPdf = new MockMultipartFile(
                "file", "../../resume.pdf", "application/pdf", validPdfBytes);

        mockMvc.perform(multipart("/api/resume/validate-pdf")
                        .file(validPdf)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.fileName").value("resume.pdf"));

        MockMultipartFile fakePdf = new MockMultipartFile(
                "file", "malware.pdf", "application/pdf", "MZ_NOT_A_PDF".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/resume/validate-pdf")
                        .file(fakePdf)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Invalid PDF file signature")));

        MockMultipartFile nonPdfExt = new MockMultipartFile(
                "file", "script.sh", "text/plain", "#!/bin/sh".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/resume/validate-pdf")
                        .file(nonPdfExt)
                        .header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isBadRequest());

        byte[] oversized = new byte[(int) FileValidationUtils.MAX_PDF_SIZE_BYTES + 10];
        oversized[0] = '%';
        oversized[1] = 'P';
        oversized[2] = 'D';
        oversized[3] = 'F';
        oversized[4] = '-';
        MockMultipartFile hugeFile = new MockMultipartFile("file", "huge.pdf", "application/pdf", oversized);
        assertThrows(IllegalArgumentException.class, () -> FileValidationUtils.validatePdfUpload(hugeFile));
        assertNull(FileValidationUtils.sanitizeFileName(null));
    }
}
