package com.re.ss14btth;

public class Main {
    public static void main(String[] args) {

        WalletService service = new WalletService();

        // test recharge
        service.rechargeMoney(1L, 100.0);

        // test cache
        service.testCache(1L);

        // test transfer rollback
        service.transferMoney(1L, 2L, 50.0);

        // test lazy
        service.showWalletLazy(1L); // lỗi

        // fix
        service.showWalletJoinFetch(1L);
    }
}
