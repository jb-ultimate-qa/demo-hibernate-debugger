package my.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoHibernateDebuggerApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(DemoHibernateDebuggerApplication.class);

        // change profile to switch between runners
//        app.setAdditionalProfiles(AppProfile.N_PLUS_ONE);
//        app.setAdditionalProfiles(AppProfile.QUERY_TYPE);
//        app.setAdditionalProfiles(AppProfile.POSTGRES, AppProfile.QUERY_TYPE);
        app.run(args);
    }

}
