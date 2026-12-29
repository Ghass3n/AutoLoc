package tn.esprit.autoloc.autolocapi.service;

public class AopTestSubject {
    public String success(String argument) {
        return "ok-" + argument;
    }

    public String slow() throws InterruptedException {
        Thread.sleep(1100);
        return "slow";
    }

    public void fail() {
        throw new IllegalStateException("test exception");
    }
}
