package com.re.ss14btth;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WalletService {

    @Autowired
    private SessionFactory sessionFactory;

    public void rechargeMoney(Long walletId, Double amount) {

        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Wallet wallet = session.find(Wallet.class, walletId);

            wallet.setBalance(wallet.getBalance() + amount);

            TransactionHistory history =
                    new TransactionHistory(amount, "Nap tien", wallet);

            session.persist(history);

            tx.commit();

            System.out.println("Nap tien thanh cong");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Loi: " + e.getMessage());
        } finally {
            session.close();
        }
    }


    public void testCache(Long walletId) {

        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        Wallet w1 = session.find(Wallet.class, walletId);
        Wallet w2 = session.find(Wallet.class, walletId);
        Wallet w3 = session.find(Wallet.class, walletId);

        tx.commit();
        session.close();
    }


    public void transferMoney(Long fromId, Long toId, Double amount) {

        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            session.createNativeQuery("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ").executeUpdate();

            Wallet from = session.find(Wallet.class, fromId);
            Wallet to = session.find(Wallet.class, toId);

            if (from.getBalance() < amount) {
                throw new RuntimeException("Khong du tien");
            }

            from.setBalance(from.getBalance() - amount);

            int x = 1 / 0;

            to.setBalance(to.getBalance() + amount);

            session.persist(new TransactionHistory(-amount, "Chuyen tien", from));
            session.persist(new TransactionHistory(amount, "Nhan tien", to));

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Transfer fail -> rollback");
        } finally {
            session.close();
        }
    }

    public void showWalletLazy(Long id) {

        Session session = sessionFactory.openSession();
        Wallet wallet = session.find(Wallet.class, id);
        session.close();

        System.out.println(wallet.getHistories().size());
    }

    public void showWalletJoinFetch(Long id) {

        Session session = sessionFactory.openSession();

        Query<Wallet> query = session.createQuery(
                "SELECT w FROM Wallet w LEFT JOIN FETCH w.histories WHERE w.id = :id",
                Wallet.class);

        query.setParameter("id", id);

        Wallet wallet = query.uniqueResult();

        session.close();

        System.out.println(wallet.getHistories().size());
    }
}