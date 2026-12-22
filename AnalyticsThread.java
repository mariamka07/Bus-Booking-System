package bus.ticket.booking.sysytem;

public class AnalyticsThread implements Runnable {
    private String reportName;

    public AnalyticsThread(String reportName) {
        this.reportName = reportName;
    }

    @Override
    public void run() {
        try {
            System.out.println("\n[SYSTEM THREAD]: Computing " + reportName + " in background...");
            Thread.sleep(1000);
            System.out.println("[SYSTEM THREAD]: " + reportName + " calculated successfully.\n");
        } catch (InterruptedException e) {
            System.err.println("Analytics calculation interrupted.");
        }
    }
    
}