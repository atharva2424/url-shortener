package com.example.UrlShortener.Service;

import com.example.UrlShortener.Entity.UrlObject;
import com.example.UrlShortener.Repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @Test
    void shortenUrl_savesAndReturnsNewShortCode() {
        when(urlRepository.findByOriginalUrl(any())).thenReturn(null);
        when(urlRepository.findByShortCode(any())).thenReturn(null);

        String code = urlService.shortenUrl("https://example.com");

        assertNotNull(code);
        assertEquals(6, code.length());
        assertTrue(code.matches("[a-z]{6}"));
        verify(urlRepository).save(any(UrlObject.class));
    }

    @Test
    void shortenUrl_returnsExistingCodeWhenUrlNotExpired() {
        UrlObject existing = new UrlObject("abc123", "https://example.com",
                LocalDateTime.now().minusMinutes(1),
                LocalDateTime.now().plusDays(30),
                "active", 5L);

        when(urlRepository.findByOriginalUrl("https://example.com")).thenReturn(existing);

        String code = urlService.shortenUrl("https://example.com");

        assertEquals("abc123", code);
        verify(urlRepository, never()).save(any());
    }

    @Test
    void shortenUrl_generatesNewCodeWhenExistingUrlExpired() {
        UrlObject expired = new UrlObject("old123", "https://example.com",
                LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now().minusMinutes(5),
                "active", 2L);

        when(urlRepository.findByOriginalUrl("https://example.com")).thenReturn(expired);
        when(urlRepository.findByShortCode(any())).thenReturn(null);

        String code = urlService.shortenUrl("https://example.com");

        assertNotEquals("old123", code);
        ArgumentCaptor<UrlObject> captor = ArgumentCaptor.forClass(UrlObject.class);
        verify(urlRepository, times(2)).save(captor.capture());

        UrlObject savedExpired = captor.getAllValues().get(0);
        assertEquals("Expired", savedExpired.getStatus());
    }

    @Test
    void getOriginalUrl_returnsUrlAndIncrementsClickCount() {
        UrlObject active = new UrlObject("abc123", "https://example.com",
                LocalDateTime.now().minusMinutes(1),
                LocalDateTime.now().plusDays(30),
                "active", 3L);

        when(urlRepository.findByShortCode("abc123")).thenReturn(active);

        String result = urlService.getOriginalUrl("abc123");

        assertEquals("https://example.com", result);
        ArgumentCaptor<UrlObject> captor = ArgumentCaptor.forClass(UrlObject.class);
        verify(urlRepository).save(captor.capture());
        assertEquals(4L, captor.getValue().getClickCount());
    }

    @Test
    void getOriginalUrl_returnsLinkExpiredAndSetsStatus() {
        UrlObject expired = new UrlObject("abc123", "https://example.com",
                LocalDateTime.now().minusMinutes(10),
                LocalDateTime.now().minusMinutes(5),
                "active", 1L);

        when(urlRepository.findByShortCode("abc123")).thenReturn(expired);

        String result = urlService.getOriginalUrl("abc123");

        assertEquals("Link Expired", result);
        ArgumentCaptor<UrlObject> captor = ArgumentCaptor.forClass(UrlObject.class);
        verify(urlRepository).save(captor.capture());
        assertEquals("Expired", captor.getValue().getStatus());
    }

    @Test
    void getOriginalUrl_returnsNullForUnknownCode() {
        when(urlRepository.findByShortCode("unknown")).thenReturn(null);

        String result = urlService.getOriginalUrl("unknown");

        assertNull(result);
        verify(urlRepository, never()).save(any());
    }
}
