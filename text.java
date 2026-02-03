import java.util.*;
import java.time.*;

class Main {

static enum AccountStatus {
ACTIVE, BLOCKED
}

static enum TransactionType {
DEPOSIT, WITHDRAW, TRANSFER
}

static enum TransactionStatus {
SUCCESS, FAILED
}

static class Account {
int accountId;
String holderName;
double balance;
AccountStatus status;
int transactionCount;

Account(int accountId, String holderName, double balance, AccountStatus status){
this.accountId = accountId;
this.holderName = holderName;
this.balance = balance;
this.status = status;
this.transactionCount = 0;
}
}

static class Transaction {
String transactionId;
TransactionType type;
TransactionStatus status;
String message;
LocalDateTime time;

Transaction(TransactionType type, TransactionStatus status, String message){
this.transactionId = UUID.randomUUID().toString();
this.type = type;
this.status = status;
this.message = message;
this.time = LocalDateTime.now();
}
}

static class BankService {

HashMap<Integer, Account> accounts = new HashMap<>();
List<Transaction> transactions = new ArrayList<>();
int failedCount = 0;

void addAccount(Account acc){
accounts.put(acc.accountId, acc);
}

void deposit(int id, double amount){
Account acc = accounts.get(id);
if(acc == null || acc.status == AccountStatus.BLOCKED || amount <= 0){
fail(TransactionType.DEPOSIT, "Invalid deposit");
return;
}
acc.balance += amount;
acc.transactionCount++;
success(TransactionType.DEPOSIT, "Deposit successful");
}

void withdraw(int id, double amount){
Account acc = accounts.get(id);
if(acc == null || acc.status == AccountStatus.BLOCKED || amount <= 0 || acc.balance < amount){
fail(TransactionType.WITHDRAW, "Withdraw failed");
return;
}
acc.balance -= amount;
acc.transactionCount++;
success(TransactionType.WITHDRAW, "Withdraw successful");
}

void transfer(int from, int to, double amount){
Account a = accounts.get(from);
Account b = accounts.get(to);

if(a == null || b == null || a.status == AccountStatus.BLOCKED || b.status == AccountStatus.BLOCKED || amount <= 0 || a.balance < amount){
fail(TransactionType.TRANSFER, "Transfer failed");
return;
}

a.balance -= amount;
b.balance += amount;
a.transactionCount++;
b.transactionCount++;
success(TransactionType.TRANSFER, "Transfer successful");
}

void success(TransactionType type, String msg){
transactions.add(new Transaction(type, TransactionStatus.SUCCESS, msg));
}

void fail(TransactionType type, String msg){
transactions.add(new Transaction(type, TransactionStatus.FAILED, msg));
failedCount++;
}

void report(){
double total = 0;
int maxTx = 0;
int activeId = -1;

List<Integer> keys = new ArrayList<>(accounts.keySet());
Collections.sort(keys);

System.out.println("Account Summary:");
for(int id : keys){
Account acc = accounts.get(id);
System.out.println(acc.accountId + " " + acc.holderName + " " + acc.balance);
total += acc.balance;
if(acc.transactionCount > maxTx){
maxTx = acc.transactionCount;
activeId = acc.accountId;
}
}

System.out.println();
System.out.println("Bank Report:");
System.out.println("Total Balance: " + total);
System.out.println("Failed Transactions: " + failedCount);
System.out.println("Most Active Account: " + activeId);
}
}

public static void main(String[] args){

Scanner sc = new Scanner(System.in);
BankService bank = new BankService();

int n = sc.nextInt();
for(int i=0;i<n;i++){
int id = sc.nextInt();
String name = sc.next();
double bal = sc.nextDouble();
AccountStatus status = AccountStatus.valueOf(sc.next());
bank.addAccount(new Account(id, name, bal, status));
}

int t = sc.nextInt();
for(int i=0;i<t;i++){
String type = sc.next();
if(type.equals("DEPOSIT")){
bank.deposit(sc.nextInt(), sc.nextDouble());
}
else if(type.equals("WITHDRAW")){
bank.withdraw(sc.nextInt(), sc.nextDouble());
}
else if(type.equals("TRANSFER")){
bank.transfer(sc.nextInt(), sc.nextInt(), sc.nextDouble());
}
}

bank.report();
}
}
