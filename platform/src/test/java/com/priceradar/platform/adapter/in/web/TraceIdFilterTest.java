package com.priceradar.platform.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.priceradar.testsupport.Covers;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@Covers("US-T001")
class TraceIdFilterTest {

    private static final String ID = "4bf92f3577b34da6a3ce929d0e0e4736";

    @Test
    void continuesValidTraceparent() throws Exception {
        assertThat(traceIdFor("00-" + ID + "-00f067aa0ba902b7-01")).isEqualTo(ID);
    }

    @Test
    void replacesInvalidTraceparent() throws Exception {
        assertThat(traceIdFor("not-a-trace")).matches("[0-9a-f]{32}").isNotEqualTo(ID);
    }

    private static String traceIdFor(String traceparent) throws ServletException, IOException {
        var request = new MockHttpServletRequest();
        request.addHeader("traceparent", traceparent);
        var response = new MockHttpServletResponse();
        new TraceIdFilter().doFilter(request, response, new MockFilterChain());
        return response.getHeader("X-Trace-Id");
    }
}
