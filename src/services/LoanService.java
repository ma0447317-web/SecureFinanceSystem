package services;

public class LoanService {
    public double calculateEMI(double principal, double annualRate, int months) {
        double monthlyRate = (annualRate / 100) / 12;
        return (principal * monthlyRate * Math.pow(1 + monthlyRate, months)) 
                / (Math.pow(1 + monthlyRate, months) - 1);
    }

    public String checkCreditScore(double balance) {
        if (balance > 50000) return "APPROVED";
        if (balance > 10000) return "PENDING REVIEW";
        return "REJECTED";
    }
}