
package com.smartbudget.controller;

import com.smartbudget.dto.settlement.CreateSettlementRequest;
import com.smartbudget.project.Project;
import com.smartbudget.settlement.Settlement;
import com.smartbudget.controller.SettlementController;
import com.smartbudget.settlement.SettlementService;
import com.smartbudget.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SettlementController.class)
@AutoConfigureMockMvc(addFilters = false)
class SettlementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SettlementService settlementService;

    private User currentUser;
    private UsernamePasswordAuthenticationToken authentication;

    @BeforeEach
    void setUp() {
        currentUser = mock(User.class);
        when(currentUser.getId()).thenReturn(10L);

        authentication =
                new UsernamePasswordAuthenticationToken(
                        currentUser, null
                );
    }

    // Create settlement successfully
    @Test
    void createSettlement_shouldReturn201() throws Exception {

        Settlement settlement = mockSettlement();

        when(settlementService.createSettlement(
                eq(1L),
                eq(10L),
                eq(20L),
                eq(new BigDecimal("25.50")),
                any(OffsetDateTime.class),
                eq("Dinner")
        )).thenReturn(settlement);

        mockMvc.perform(post("/api/projects/1/settlements")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "toUserId": 20,
                                    "amount": 25.50,
                                    "settledAt": "2026-12-09T14:00:00+01:00",
                                    "note": "Dinner"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.amount").value(25.50))
                .andExpect(jsonPath("$.fromUserId").value(10))
                .andExpect(jsonPath("$.toUserId").value(20));

        verify(settlementService).createSettlement(
                eq(1L),
                eq(10L),
                eq(20L),
                eq(new BigDecimal("25.50")),
                any(OffsetDateTime.class),
                eq("Dinner")
        );
    }

    // Missing receiver should return 400
    @Test
    void createSettlement_withoutReceiver_shouldReturn400()
            throws Exception {

        mockMvc.perform(post("/api/projects/1/settlements")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "amount": 25.50,
                                    "note": "Dinner"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(settlementService);
    }

    // Negative amount should return 400
    @Test
    void createSettlement_withNegativeAmount_shouldReturn400()
            throws Exception {

        mockMvc.perform(post("/api/projects/1/settlements")
                        .principal(authentication)
                        .contentType("application/json")
                        .content("""
                                {
                                    "toUserId": 20,
                                    "amount": -25.50
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(settlementService);
    }

    // Get all project settlements
    @Test
    void getProjectSettlements_shouldReturn200() throws Exception {

        Settlement settlement = mockSettlement();

        when(settlementService.getProjectSettlements(1L, 10L))
                .thenReturn(List.of(settlement));

        mockMvc.perform(get("/api/projects/1/settlements")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(100));

        verify(settlementService)
                .getProjectSettlements(1L, 10L);
    }

    // Get sent settlements
    @Test
    void getSentSettlements_shouldReturn200() throws Exception {

        when(settlementService.getSettlementsFromUser(10L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/settlements/sent")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(settlementService).getSettlementsFromUser(10L);
    }

    // Get received settlements
    @Test
    void getReceivedSettlements_shouldReturn200() throws Exception {

        when(settlementService.getSettlementsToUser(10L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/settlements/received")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(settlementService).getSettlementsToUser(10L);
    }

    // Get user's settlements in a project
    @Test
    void getMyProjectSettlements_shouldReturn200() throws Exception {

        when(settlementService.getUserSettlementsInProject(1L, 10L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/projects/1/settlements/me")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(settlementService)
                .getUserSettlementsInProject(1L, 10L);
    }

    private Settlement mockSettlement() {

        Settlement settlement = mock(Settlement.class);
        Project project = mock(Project.class);
        User fromUser = mock(User.class);
        User toUser = mock(User.class);

        when(settlement.getId()).thenReturn(100L);
        when(settlement.getProject()).thenReturn(project);
        when(settlement.getFromUser()).thenReturn(fromUser);
        when(settlement.getToUser()).thenReturn(toUser);
        when(settlement.getAmount())
                .thenReturn(new BigDecimal("25.50"));
        when(settlement.getSettledAt())
                .thenReturn(OffsetDateTime.parse(
                        "2026-12-09T14:00:00+01:00"
                ));
        when(settlement.getNote()).thenReturn("Dinner");

        when(project.getId()).thenReturn(1L);
        when(fromUser.getId()).thenReturn(10L);
        when(toUser.getId()).thenReturn(20L);

        return settlement;
    }
}
