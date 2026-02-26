package com.rosaleens.miniwise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MiniwiseApplication {

	public static void main(String[] args) {
        SpringApplication.run(MiniwiseApplication.class, args);
	}

    /*@Bean
    CommandLineRunner runner(AccountRepository accountRepository) {
        Account account  = new Account();
        // account.setUsername("admin");

        accountRepository.save(account);
        Account saved = accountRepository.findById(account.getId());
        return null;
    } */

}
