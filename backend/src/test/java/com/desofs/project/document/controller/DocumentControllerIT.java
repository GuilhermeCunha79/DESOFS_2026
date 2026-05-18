package com.desofs.project.document.controller;

import com.desofs.project.config.JwtService;
import com.desofs.project.department.model.Department;
import com.desofs.project.department.repositories.DepartmentRepository;
import com.desofs.project.document.dtos.DocumentDto;
import com.desofs.project.document.model.Document;
import com.desofs.project.document.repositories.DocumentRepository;
import com.desofs.project.document.services.DocumentService;
import com.desofs.project.user.model.Role;
import com.desofs.project.user.model.User;
import com.desofs.project.user.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;


import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DocumentControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private JwtService jwtService;

    private User owner;
    private User viewer;
    @Autowired
    private DocumentService documentService;

    @BeforeEach
    void setup() {
        documentRepository.deleteAll();
        userRepository.deleteAll();
        departmentRepository.deleteAll();

        owner = userRepository.save(User.builder()
                .username("doc_owner")
                .email("doc_owner@example.com")
                .password("$2a$10$7sD4G4YDYv6J8r5EqP8GXul8mgxXp95LQn9rj7XOxQw4AiVC6YQ7G")
                .role(Role.USER)
                .build());

        viewer = userRepository.save(User.builder()
                .username("doc_viewer")
                .email("doc_viewer@example.com")
                .password("$2a$10$7sD4G4YDYv6J8r5EqP8GXul8mgxXp95LQn9rj7XOxQw4AiVC6YQ7G")
                .role(Role.USER)
                .build());
    }

    @Test
    void listDocuments_WithoutToken_Returns401() throws Exception {
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getDocument_AsNonOwner_Returns403AndSafeMessage() throws Exception {
        Document document = documentRepository.save(Document.builder()
                .filename("private.txt")
                .filepath("/tmp/desofs-test-storage/private.txt")
                .contentType("text/plain")
                .size(12L)
                .owner(owner)
                .build());

        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents/" + document.getId())
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("about:access-denied"))
                .andExpect(jsonPath("$.detail").value("Access denied"));
    }

    @Test
    void downloadDocument_AsNonOwner_Returns403() throws Exception {
        Document document = documentRepository.save(Document.builder()
                .filename("private.txt")
                .filepath("/tmp/desofs-test-storage/private.txt")
                .contentType("text/plain")
                .size(12L)
                .owner(owner)
                .build());

        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents/" + document.getId() + "/download")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void downloadDocument_AsOwner_ReturnsFile() throws Exception {
        DocumentDto uploaded = documentService.upload(
                new MockMultipartFile("file", "private.txt", "text/plain", "Hello World!".getBytes()),
                owner.getUsername(),
                null
        );

        String ownerToken = jwtService.generateToken(toUserDetails(owner));

        mockMvc.perform(get("/api/documents/" + uploaded.getId() + "/download")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"" + uploaded.getId() + "\""))
                .andExpect(content().bytes("Hello World!".getBytes()));

        // cleanup
        documentService.deleteDocument(uploaded.getId(), owner.getUsername());
    }

    @Test
    void listDocuments_FiltersUnauthorizedDocuments() throws Exception {
        saveDocument("owner-only.txt", owner);
        Document viewerDocument = saveDocument("viewer-only.txt", viewer);

        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(viewerDocument.getId().toString()));
    }

    @Test
    void listDocuments_ReturnsPaginatedVisibleDocuments() throws Exception {
        saveDocument("alpha.txt", viewer);
        saveDocument("beta.txt", viewer);
        saveDocument("owner-only.txt", owner);

        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents/directory")
                        .param("page", "0")
                        .param("size", "1")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.totalElements", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)));
    }

    @Test
    void listDocuments_FiltersByFilename() throws Exception {
        Document report = saveDocument("finance-report.pdf", viewer);
        saveDocument("notes.txt", viewer);

        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents/directory")
                        .param("filename", "report")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(report.getId().toString()))
                .andExpect(jsonPath("$.totalElements", is(1)))
                .andExpect(jsonPath("$.totalPages", is(1)));
    }

    @Test
    void listDocuments_FiltersByDepartment() throws Exception {
        Department finance = departmentRepository.save(Department.builder()
                .name("Finance")
                .description("Finance documents")
                .createdBy(viewer.getId())
                .build());
        Document budget = saveDocument("budget.pdf", viewer, finance);
        saveDocument("personal.txt", viewer);

        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents/directory")
                        .param("departmentId", finance.getId().toString())
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(budget.getId().toString()))
                .andExpect(jsonPath("$.totalElements", is(1)))
                .andExpect(jsonPath("$.totalPages", is(1)));
    }

    @Test
    void listDocuments_CannotUseInvalidPaginationParameters() throws Exception {
        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents/directory")
                        .param("page", "-1")
                        .param("size", "20")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/documents/directory")
                        .param("page", "0")
                        .param("size", "101")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listDocuments_CannotUseInvalidDirectoryFilters() throws Exception {
        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents/directory")
                        .param("filename", "a".repeat(256))
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("about:validation-error"));

        mockMvc.perform(get("/api/documents/directory")
                        .param("departmentId", "not-a-uuid")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("about:validation-error"));
    }

    private Document saveDocument(String filename, User owner) {
        return saveDocument(filename, owner, null);
    }

    private Document saveDocument(String filename, User owner, Department department) {
        return documentRepository.save(Document.builder()
                .filename(filename)
                .filepath("/tmp/desofs-test-storage/" + filename)
                .contentType("text/plain")
                .size(8L)
                .owner(owner)
                .department(department)
                .build());
    }

    private UserDetails toUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }
}
