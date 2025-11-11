package com.payment;

public class CryptoCurrency extends Payment {
    private String walletAddress;
    private String coinType;

    public CryptoCurrency(String accountNumber, String accountHolder, String walletAddress, String coinType) {
        super(accountNumber, accountHolder);
        this.walletAddress = walletAddress;
        this.coinType = coinType;
    }

    public String getWalletAddress() {
        return walletAddress;
    }

    public String getCoinType() {
        return coinType;
    }

    @Override
    public boolean validateAccount() {
        return walletAddress.length() > 20;
    }

    @Override
    public String getPaymentMethod() {
        return "Cryptocurrency (" + coinType + ")";
    }

    @Override
    public void printReceipt(double amount) {
        super.printReceipt(amount);
        System.out.println("  Wallet: " + walletAddress.substring(0, 8) + "..." +
                walletAddress.substring(walletAddress.length() - 8));
        System.out.println("  Coin: " + coinType);
    }
}