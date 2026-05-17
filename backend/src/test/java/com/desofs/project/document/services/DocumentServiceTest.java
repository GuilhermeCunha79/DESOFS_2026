package com.desofs.project.document.services;

import com.desofs.project.audit.services.IAuditService;
import com.desofs.project.department.repositories.DepartmentRepository;
import com.desofs.project.document.dtos.DocumentDto;
import com.desofs.project.document.mapper.DocumentDtoMapper;
import com.desofs.project.document.model.Document;
import com.desofs.project.document.repositories.DocumentRepository;
import com.desofs.project.infrastructure.filesystem.FileStorageService;
import com.desofs.project.shared.dtos.PageResponse;
import com.desofs.project.user.model.Role;
import com.desofs.project.user.model.User;
import com.desofs.project.user.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private IAuditService auditService;

    @Mock
    private DocumentDtoMapper documentDtoMapper;

    @InjectMocks
    private DocumentService documentService;

    private User testUser;
    private Document testDocument;
    private UUID testUserId;
    private UUID testDocId;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(documentService, "storagePath", "./test-uploads");

        testUserId = UUID.randomUUID();
        testDocId = UUID.randomUUID();

        testUser = User.builder()
                .id(testUserId)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();

        testDocument = Document.builder()
                .id(testDocId)
                .filename("test.txt")
                .filepath("./test-uploads/" + testUserId + "/test.txt")
                .contentType("text/plain")
                .size(100L)
                .owner(testUser)
                .build();
    }

    @Test
    void upload_WhenValidFile_StoresAndReturnsDto() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "test content".getBytes());

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(fileStorageService.storeFile(anyString(), anyString(), any(byte[].class)))
                .thenReturn("./test-uploads/" + testUserId + "/test.txt");
        when(documentRepository.save(any(Document.class))).thenReturn(testDocument);
        when(documentDtoMapper.toDto(testDocument)).thenReturn(DocumentDto.builder().id(testDocId).filename("test.txt").ownerId(testUserId).build());
        when(auditService.log(anyString(), anyString(), anyString(), any(), anyString())).thenReturn(null);

        DocumentDto result = documentService.upload(file, "testuser", null);

        assertThat(result).isNotNull();
        assertThat(result.getFilename()).isEqualTo("test.txt");
        verify(fileStorageService).storeFile(anyString(), anyString(), any(byte[].class));
        verify(documentRepository).save(any(Document.class));
    }

    @Test
    void listDocuments_WhenVisibleDocuments_ReturnsPagedResponse() {
        Pageable pageable = PageRequest.of(0, 1);
        DocumentDto dto = DocumentDto.builder()
                .id(testDocId)
                .filename("test.txt")
                .ownerId(testUserId)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(documentRepository.listDocuments(testUserId, Role.USER, "test", null, pageable))
                .thenReturn(new PageImpl<>(List.of(testDocument), pageable, 2));
        when(documentDtoMapper.toDto(testDocument)).thenReturn(dto);

        PageResponse<DocumentDto> result = documentService.listDocuments("testuser", " test ", null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getFilename()).isEqualTo("test.txt");
        assertThat(result.getPage()).isZero();
        assertThat(result.getSize()).isEqualTo(1);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(2);
        verify(documentRepository).listDocuments(testUserId, Role.USER, "test", null, pageable);
    }

    @Test
    void listDocuments_WhenNoDocuments_ReturnsEmptyPagedResponse() {
        Pageable pageable = PageRequest.of(0, 10);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(documentRepository.listDocuments(testUserId, Role.USER, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PageResponse<DocumentDto> result = documentService.listDocuments("testuser", " ", null, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getPage()).isZero();
        assertThat(result.getSize()).isEqualTo(10);
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getTotalPages()).isZero();
        verify(documentRepository).listDocuments(testUserId, Role.USER, null, null, pageable);
    }
}
