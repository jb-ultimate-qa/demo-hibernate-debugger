package my.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoHibernateDebuggerApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(DemoHibernateDebuggerApplication.class);
        app.setAdditionalProfiles(AppProfile.N_PLUS_ONE);      // change profile to switch between runners
        app.run(args);
    }

}
