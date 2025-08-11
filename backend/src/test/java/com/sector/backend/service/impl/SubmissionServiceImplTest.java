package com.sector.backend.service.impl;

import com.sector.backend.domain.SectorEntity;
import com.sector.backend.domain.UserSubmission;
import com.sector.backend.dto.SectorDto;
import com.sector.backend.dto.SubmissionRequest;
import com.sector.backend.dto.SubmissionResponse;
import com.sector.backend.repository.SectorRepository;
import com.sector.backend.repository.UserSubmissionRepository;
import com.sector.backend.service.SubmissionService;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class SubmissionServiceImplTest {
    private UserSubmissionRepository repo;
    private SectorRepository sectors;

    @BeforeEach
    void setup() {
        repo = mock(UserSubmissionRepository.class);
        sectors = mock(SectorRepository.class);
    }

    @Test
    void saveOrUpdate_createsNew_whenNoSession() {
        // request
        SubmissionRequest req = new SubmissionRequest(
                "Alice", List.of(1L, 19L), true
        );

        // sectors
        SectorEntity s1 = new SectorEntity(); s1.setId(1L); s1.setName("Manufacturing");
        SectorEntity s2 = new SectorEntity(); s2.setId(19L); s2.setName("Construction materials");
        when(sectors.findById(1L)).thenReturn(Optional.of(s1));
        when(sectors.findById(19L)).thenReturn(Optional.of(s2));

        // repo save behavior
        UserSubmission saved = new UserSubmission();
        saved.setId(42L);
        saved.setName("Alice");
        saved.setAgree(true);
        saved.getSectors().addAll(Set.of(s1, s2));
        when(repo.save(any(UserSubmission.class))).thenReturn(saved);

        // static session store: no session yet
        try (MockedStatic<SessionStore> sessionMock = mockStatic(SessionStore.class)) {
            sessionMock.when(() -> SessionStore.has(null)).thenReturn(false);
            sessionMock.when(() -> SessionStore.put(anyString(), anyLong())).thenAnswer(inv -> null);

            SubmissionService service = new SubmissionServiceImpl(repo, sectors);
            SubmissionResponse res = service.saveOrUpdate(null, req);

            assertThat(res).isNotNull();
            assertThat(res.id()).isEqualTo(42L);
            assertThat(res.name()).isEqualTo("Alice");
            assertThat(res.agree()).isTrue();
            assertThat(res.sectors()).extracting(SectorDto::getId).containsExactlyInAnyOrder(1L, 19L);

            verify(repo, times(1)).save(any(UserSubmission.class));
        }
    }

    @Test
    void saveOrUpdate_updatesExisting_whenSessionPresent() {
        SubmissionRequest req = new SubmissionRequest("Bob", List.of(1L), false);

        SectorEntity s1 = new SectorEntity(); s1.setId(1L); s1.setName("Manufacturing");
        when(sectors.findById(1L)).thenReturn(Optional.of(s1));

        UserSubmission existing = new UserSubmission();
        existing.setId(100L);
        existing.setName("Old");
        when(repo.findById(100L)).thenReturn(Optional.of(existing));
        when(repo.save(any(UserSubmission.class))).thenAnswer(inv -> inv.getArgument(0));

        try (MockedStatic<SessionStore> sessionMock = mockStatic(SessionStore.class)) {
            sessionMock.when(() -> SessionStore.has("sess-1")).thenReturn(true);
            sessionMock.when(() -> SessionStore.get("sess-1")).thenReturn(100L);

            SubmissionService service = new SubmissionServiceImpl(repo, sectors);
            SubmissionResponse res = service.saveOrUpdate("sess-1", req);

            assertThat(res.id()).isEqualTo(100L);
            assertThat(res.name()).isEqualTo("Bob");
            assertThat(res.agree()).isFalse();
            assertThat(res.sectors()).extracting(SectorDto::getId).containsExactly(1L);

            verify(repo).findById(100L);
            verify(repo).save(any(UserSubmission.class));
        }
    }

    @Test
    void getCurrent_returnsNull_whenNoSession() {
        try (MockedStatic<SessionStore> sessionMock = mockStatic(SessionStore.class)) {
            sessionMock.when(() -> SessionStore.has(null)).thenReturn(false);

            SubmissionService service = new SubmissionServiceImpl(repo, sectors);
            SubmissionResponse res = service.getCurrent(null);
            assertThat(res).isNull();
        }
    }

    @Test
    void getCurrent_returnsResponse_whenSessionFound() {
        UserSubmission sub = new UserSubmission();
        sub.setId(7L);
        sub.setName("Jane");
        SectorEntity s = new SectorEntity(); s.setId(19L); s.setName("Construction materials");
        sub.getSectors().add(s);

        when(repo.findById(7L)).thenReturn(Optional.of(sub));

        try (MockedStatic<SessionStore> sessionMock = mockStatic(SessionStore.class)) {
            sessionMock.when(() -> SessionStore.has("sess")).thenReturn(true);
            sessionMock.when(() -> SessionStore.get("sess")).thenReturn(7L);

            SubmissionService service = new SubmissionServiceImpl(repo, sectors);
            SubmissionResponse res = service.getCurrent("sess");

            assertThat(res).isNotNull();
            assertThat(res.id()).isEqualTo(7L);
            assertThat(res.name()).isEqualTo("Jane");
            assertThat(res.sectors()).extracting(SectorDto::getId).containsExactly(19L);
        }
    }
}
