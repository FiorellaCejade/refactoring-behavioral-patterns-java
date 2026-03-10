import java.util.*;

// MODELO

enum Severity { BASIC, MEDIUM, CRITICAL }

class Ticket {
    public int id;
    public Severity severity;
    public String customerType;

    public Ticket(int id, Severity severity, String customerType) {
        this.id = id;
        this.severity = severity;
        this.customerType = customerType;
    }
}

// STRATEGY - SLA

interface ISlaStrategy {
    int calculateTime();
}

class PremiumSlaStrategy implements ISlaStrategy {
    public int calculateTime() {
        return 2;
    }
}

class EnterpriseSlaStrategy implements ISlaStrategy {
    public int calculateTime() {
        return 1;
    }
}

class StandardSlaStrategy implements ISlaStrategy {
    public int calculateTime() {
        return 24;
    }
}

// CHAIN OF RESPONSIBILITY

abstract class SupportHandler {

    protected SupportHandler next;

    public void setNext(SupportHandler next) {
        this.next = next;
    }

    public abstract boolean handle(Ticket ticket);
}

class LevelOneSupport extends SupportHandler {

    public boolean handle(Ticket ticket) {

        if (ticket.severity == Severity.BASIC) {
            System.out.println("Atendido por Soporte Nivel 1. Resuelto.");
            return true;
        }

        if (next != null) {
            return next.handle(ticket);
        }

        return false;
    }
}

class LevelTwoSupport extends SupportHandler {

    public boolean handle(Ticket ticket) {

        if (ticket.severity == Severity.MEDIUM) {
            System.out.println("Atendido por Soporte Nivel 2. Resuelto.");
            return true;
        }

        if (next != null) {
            return next.handle(ticket);
        }

        return false;
    }
}

class ManagerSupport extends SupportHandler {

    public boolean handle(Ticket ticket) {

        if (ticket.severity == Severity.CRITICAL) {
            System.out.println("Atendido por Gerente de Soporte. Resuelto.");
            return true;
        }

        return false;
    }
}

// OBSERVER

interface ISupportObserver {
    void update(Ticket ticket);
}

class EmailService implements ISupportObserver {

    public void update(Ticket ticket) {
        System.out.println("Email: enviando confirmacion al cliente.");
    }
}

class SlackService implements ISupportObserver {

    public void update(Ticket ticket) {
        System.out.println("Slack: ticket resuelto #" + ticket.id);
    }
}

class BillingService implements ISupportObserver {

    public void update(Ticket ticket) {

        if (ticket.customerType.equals("Premium") || ticket.customerType.equals("Enterprise")) {
            System.out.println("Billing: registrando cargo por soporte.");
        }
    }
}

// HELPDESK

class HelpDesk {

    private List<ISupportObserver> observers = new ArrayList<>();

    public void addObserver(ISupportObserver obs) {
        observers.add(obs);
    }

    public void notifyObservers(Ticket ticket) {
        for (ISupportObserver obs : observers) {
            obs.update(ticket);
        }
    }

    public void processTicket(Ticket ticket) {

        System.out.println("\n>>> Procesando Ticket #" + ticket.id + " (" + ticket.customerType + " - " + ticket.severity + ")");

       
        // STRATEGY



        ISlaStrategy strategy;

        if (ticket.customerType.equals("Premium")) {
            strategy = new PremiumSlaStrategy();
        } else if (ticket.customerType.equals("Enterprise")) {
            strategy = new EnterpriseSlaStrategy();
        } else {
            strategy = new StandardSlaStrategy();
        }

        int estimated = strategy.calculateTime();

        System.out.println("Tiempo estimado de resolucion: " + estimated + "h");

        // CHAIN OF RESPONSIBILITY

        SupportHandler level1 = new LevelOneSupport();
        SupportHandler level2 = new LevelTwoSupport();
        SupportHandler manager = new ManagerSupport();

        level1.setNext(level2);
        level2.setNext(manager);

        boolean solved = level1.handle(ticket);

        if (!solved) {
            System.out.println("Nadie pudo resolver el ticket.");
            return;
        }

        // OBSERVER

        System.out.println("-- Notificando --");
        notifyObservers(ticket);
    }
}

// MAIN

public class HelpDeskSystem {

    public static void main(String[] args) {

        HelpDesk helpDesk = new HelpDesk();

        helpDesk.addObserver(new EmailService());
        helpDesk.addObserver(new SlackService());
        helpDesk.addObserver(new BillingService());

        Ticket t1 = new Ticket(101, Severity.BASIC, "Standard");
        Ticket t2 = new Ticket(102, Severity.CRITICAL, "Enterprise");
        Ticket t3 = new Ticket(103, Severity.MEDIUM, "Premium");

        helpDesk.processTicket(t1);
        helpDesk.processTicket(t2);
        helpDesk.processTicket(t3);
    }
}