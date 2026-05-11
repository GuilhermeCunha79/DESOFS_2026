package com.desofs.project.document.controller;

import com.desofs.project.config.JwtService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DocumentControllerTest {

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
        documentRepository.save(Document.builder()
                .filename("owner-only.txt")
                .filepath("/tmp/desofs-test-storage/owner-only.txt")
                .contentType("text/plain")
                .size(8L)
                .owner(owner)
                .build());

        Document viewerDocument = documentRepository.save(Document.builder()
                .filename("viewer-only.txt")
                .filepath("/tmp/desofs-test-storage/viewer-only.txt")
                .contentType("text/plain")
                .size(9L)
                .owner(viewer)
                .build());

        String viewerToken = jwtService.generateToken(toUserDetails(viewer));

        mockMvc.perform(get("/api/documents")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(viewerDocument.getId().toString()));
    }

    private UserDetails toUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }
}
