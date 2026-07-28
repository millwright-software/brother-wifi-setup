package defpackage;

import javax.swing.JProgressBar;
import javax.swing.Timer;

/**
 * Shared utility for progress bar animation.
 * Replaces duplicate BarLevel inner classes in Device, Network, Submit.
 */
public class ProgressBarAnimator {
    private JProgressBar bar;
    private Timer timer;
    private boolean running;

    public ProgressBarAnimator() {
    }

    public void startProgress(JProgressBar bar) {
        this.bar = bar;
        this.running = true;
        this.timer = new Timer(100, e -> {
            if (running && this.bar != null) {
                this.bar.setValue(this.bar.getValue() + 1);
            }
        });
        this.timer.start();
    }

    public void stopProgress() {
        this.running = false;
        if (this.timer != null) {
            this.timer.stop();
        }
    }
}
