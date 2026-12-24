package io.khaminfo.askmore;

import java.io.ByteArrayOutputStream;

import java.util.TimeZone;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

import io.khaminfo.askmore.payload.ScriptToDropBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.jdbc.datasource.init.ScriptException;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.dropbox.core.DbxRequestConfig;
import com.dropbox.core.v2.DbxClientV2;

@EnableAsync
@SpringBootApplication

public class PpmtoolApplication {

	private static final String ACCESS_TOKEN = "z62njhqXOzEAAAAAAAAAAZML1_3JqgmU_SOJ8J0KP-xZUDt0ON0CSBMHWWqMNhpC";
	private static DbxRequestConfig config = DbxRequestConfig.newBuilder("dropbox/ask-more").build();
	private static DbxClientV2 client = new DbxClientV2(config, ACCESS_TOKEN);
	@Autowired
	static DataSource dataSource;

    @Bean
    BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();

    }

    @PostConstruct
    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT+3")); // set Time Zone to moscow
    }

    private static ConfigurableApplicationContext context;
    private static Thread scriptThread;

    public static void main(String[] args) {
        start(args);
        Executors.newSingleThreadScheduledExecutor()
                .scheduleAtFixedRate(() -> restart(args), 1, 1, TimeUnit.HOURS);
    }

    private static void start(String[] args) {
        context = SpringApplication.run(PpmtoolApplication.class, args);

        ScriptToDropBox task = context.getBean(ScriptToDropBox.class);
        task.setJdbc(context.getBean(JdbcTemplate.class));
        scriptThread = new Thread(task);
        scriptThread.start();
    }

    private static void restart(String[] args) {
        try {
            scriptThread.interrupt();
            scriptThread.join(30_000);
            context.close();
            start(args);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void createDefaultDB(Resource resource) {
        try {
            ResourceDatabasePopulator databasePopulator = new ResourceDatabasePopulator(resource);

            databasePopulator.setScripts(resource);

            databasePopulator.execute(dataSource);
            System.out.println("setting script done");

        } catch (ScriptException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

}
