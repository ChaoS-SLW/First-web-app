package aiwa.dao;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class StudyFlowContextListener implements ServletContextListener {
	@Override
	public void contextInitialized(ServletContextEvent event) {
		try {
			Database.initialize(event.getServletContext());
		} catch (jakarta.servlet.ServletException e) {
			throw new IllegalStateException(e);
		}
	}
}
