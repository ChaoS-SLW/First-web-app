package aiwa.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {
	@Override
	public void init(FilterConfig config) {
	}
	@Override
	public void destroy() {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		String contextPath = httpRequest.getContextPath();
		String path = httpRequest.getRequestURI().substring(contextPath.length());
		HttpSession session = httpRequest.getSession(false);
		boolean signedIn = session != null && session.getAttribute("userId") instanceof Number;
		if (signedIn && isHome(path)) {
			httpResponse.sendRedirect(httpResponse.encodeRedirectURL(contextPath + "/DashboardController"));
			return;
		}
		if (isPublic(path)) {
			chain.doFilter(request, response);
			return;
		}

		if (signedIn) {
			chain.doFilter(request, response);
			return;
		}
		String next = path;
		if (httpRequest.getQueryString() != null)
			next += "?" + httpRequest.getQueryString();
		String loginUrl = contextPath + "/LoginController?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8);
		httpResponse.sendRedirect(httpResponse.encodeRedirectURL(loginUrl));
	}

	private boolean isPublic(String path) {
		return path.equals("/") || path.equals("/index.jsp") || path.equals("/StudyController") || path.equals("/home")
				|| path.equals("/LoginController") || path.equals("/RegisterController") || path.startsWith("/assets/")
				|| path.equals("/favicon.ico");
	}

	private boolean isHome(String path) {
		return path.equals("/") || path.equals("/index.jsp") || path.equals("/StudyController")
				|| path.equals("/home");
	}
}
