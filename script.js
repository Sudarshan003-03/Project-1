let accounts = {};
let failed = 0;

function addAccount(){
let id = accId.value;
accounts[id] = {
name: name.value,
balance: Number(balance.value),
status: status.value,
tx: 0
};
log("Account added: " + id);
}

function processTransaction(){
let t = type.value;
let a = from.value;
let b = to.value;
let amt = Number(amount.value);

if(!accounts[a] || accounts[a].status === "BLOCKED"){
failed++;
log("Transaction failed");
return;
}

if(t === "DEPOSIT"){
accounts[a].balance += amt;
accounts[a].tx++;
log("Deposit successful");
}
else if(t === "WITHDRAW"){
if(accounts[a].balance < amt){
failed++;
log("Insufficient balance");
return;
}
accounts[a].balance -= amt;
accounts[a].tx++;
log("Withdraw successful");
}
else if(t === "TRANSFER"){
if(!accounts[b] || accounts[a].balance < amt){
failed++;
log("Transfer failed");
return;
}
accounts[a].balance -= amt;
accounts[b].balance += amt;
accounts[a].tx++;
accounts[b].tx++;
log("Transfer successful");
}
}

function log(msg){
output.textContent += msg + "\n";
}
