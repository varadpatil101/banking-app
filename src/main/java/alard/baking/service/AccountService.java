package alard.baking.service;

import java.util.List;


import alard.baking.dto.AccountDto;
import alard.baking.dto.TransactionDto;
import alard.baking.dto.TransferFundDto;
public interface AccountService {
AccountDto createAccount(AccountDto accountDto);

AccountDto getAccountById(Long id);

AccountDto deposit(Long id, double amount);

AccountDto withdraw(Long id, double amount);

List<AccountDto> getAllAccounts();

void deleteAccount(Long id);

void transferFunds(TransferFundDto transferFundDto);


List<TransactionDto> getAccountTransaction(Long accountId);

}


