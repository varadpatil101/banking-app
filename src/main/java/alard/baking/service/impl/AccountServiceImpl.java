package alard.baking.service.impl;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


import javax.management.RuntimeErrorException;


import org.springframework.stereotype.Service;


import alard.baking.dto.AccountDto;
import alard.baking.dto.TransactionDto;
import alard.baking.entity.Account;
import alard.baking.entity.Transaction;
import alard.baking.exception.AccountException;
import alard.baking.mapper.AccountMapper;
import alard.baking.repository.AccountRepository;
import alard.baking.repository.TransactionRepository;
import alard.baking.service.AccountService;




@Service
public class AccountServiceImpl implements AccountService{
	
	private AccountRepository accountRepository;
	private TransactionRepository transactionRepository;
	public AccountServiceImpl(AccountRepository accountRepository,TransactionRepository transactionRepository) {
	this.accountRepository = accountRepository;
	this.transactionRepository = transactionRepository;
	}





	@Override
	public AccountDto createAccount(AccountDto accountDto) {
		// TODO Auto-generated method stub
		
		Account account = AccountMapper.mapToAccount(accountDto);
		Account savedAccount =  accountRepository.save(account);
		return AccountMapper.mapToAccountDto(savedAccount);
	}







		@Override
		public AccountDto getAccountById(Long id) {
		// TODO Auto-generated method stub
		Account account = accountRepository
		.findById(id)
		.orElseThrow(() -> new AccountException("Account Does not exists"));
		return AccountMapper.mapToAccountDto(account);
		
	}
		@Override
		public AccountDto deposit(Long id, double amount) {
		// TODO Auto-generated method stub
		Account account = accountRepository
		.findById(id)
		.orElseThrow(() -> new RuntimeException("Account Does not exists"));
		double total = account.getBalance() + amount;
		account.setBalance(total);
		Account savedAccount = accountRepository.save(account);
		
		
		Transaction transaction = new Transaction();
		transaction.setAccountId(account.getId());
		transaction.setAmount(amount);
		transaction.setTransactionType("DEPOSIT");
		transaction.setTimestamp(LocalDateTime.now());
		transactionRepository.save(transaction);
		return AccountMapper.mapToAccountDto(savedAccount);
		}

		@Override
		public AccountDto withdraw(Long id, double amount) {
		// TODO Auto-generated method stub
		Account account = accountRepository.findById(id).orElseThrow(()-> new RuntimeException("Account Does not exists")); 
		if (amount>account.getBalance()) {
		throw new RuntimeException("Insufficient funds!!!");
		} 
		double total = account.getBalance()-amount;
		account.setBalance(total);
		Account savedAccount = accountRepository.save(account);
		
		Transaction transaction = new Transaction();
		transaction.setAccountId(id);
		transaction.setAmount(amount);transaction.setTransactionType("WITHDRAW");
		transaction.setTimestamp(LocalDateTime.now());
		transactionRepository.save(transaction);
		
		return AccountMapper.mapToAccountDto(savedAccount);
		}


		@Override
		public List<AccountDto> getAllAccounts() {
		// TODO Auto-generated method stub
		List<Account> accounts = accountRepository.findAll();
		return accounts.stream().map((account)->AccountMapper.mapToAccountDto(account))
		.collect(Collectors.toList());
		}

		@Override
		public void deleteAccount(Long id) {
		// TODO Auto-generated method stub
		Account account = accountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account does not Exists"));
		accountRepository.deleteById(id);
		}
		
		@Override
		public void transferFunds(alard.baking.dto.TransferFundDto transferFundDto) {
		// TODO Auto-generated method stub
		//Retrieve the account from which we send the amount.
		Account fromAccount = accountRepository.findById(transferFundDto.fromAccountId()).orElseThrow(() -> new AccountException("Account does not exists"));
		//Retrieve the account to which we send the amount.
		Account toAccount = accountRepository.findById(transferFundDto.toAccountId()).orElseThrow(() -> new AccountException("Account does not exists"));
		
		if (fromAccount.getBalance() < toAccount.getBalance()) {
			throw new RuntimeException("Insufficient amount");
			}

		
		//Debit the amount from fromAccount object.
		fromAccount.setBalance(fromAccount.getBalance()-
		transferFundDto.amount());
		//Credit the amount to toAccount object.
		toAccount.setBalance(toAccount.getBalance()+transferFundDto.amount());
		
		Transaction transaction = new Transaction();
		transaction.setAccountId(transferFundDto.fromAccountId());
		transaction.setAmount(transferFundDto.amount());
		transaction.setTransactionType("TRANSFER");
		transaction.setTimestamp(LocalDateTime.now());
		transactionRepository.save(transaction);

		
		accountRepository.save(fromAccount);
		accountRepository.save(toAccount);
		}


		@Override
		public List<TransactionDto> getAccountTransaction(Long accountId) {
		// TODO Auto-generated method stub
		List<Transaction> transactions = transactionRepository
		.findByAccountIdOrderByTimestampDesc(accountId);
		return transactions.stream()
		.map((trasaction) -> 
		convertEntityToDto(trasaction))
		.collect(Collectors.toList());
		}
		private TransactionDto convertEntityToDto(Transaction transaction) {
		return new TransactionDto(
		transaction.getId(),
		transaction.getAccountId(),
		transaction.getAmount(),
		transaction.getTransactionType(),
		transaction.getTimestamp());
		}


}
		


