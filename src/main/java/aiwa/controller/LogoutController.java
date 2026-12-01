package aiwa.controller;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import aiwa.ulti.Html;

@WebServlet("/LogoutController")
public class LogoutController extends HttpServlet {
	private static final long serialVersionUID = 1L;
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
		if (!Html.validCsrfToken(request)) {
			response.sendRedirect(request.getContextPath() + "/DashboardController");
			return;
		}
		HttpSession session = request.getSession(false);
		if (session != null)
			session.invalidate();
		response.sendRedirect(request.getContextPath() + "/LoginController?logout=1");
	}
}
