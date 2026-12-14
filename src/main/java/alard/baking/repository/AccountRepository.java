package alard.baking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import alard.baking.entity.Account;

public interface AccountRepository extends

JpaRepository<Account,Long>{
	
	
}

