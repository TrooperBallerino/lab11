package it.unibo.oop.reactivegui02;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

/**
 * Second example of reactive GUI.
 */
public final class ConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private final JLabel display = new JLabel();

    /**
     * Creates the frame of the ConcurrentGUI.
     */
    public ConcurrentGUI() {
        super();
        final JPanel panel = new JPanel();
        final Agent agent = new Agent();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(display);
        final JButton upButton = new JButton("up");
        upButton.addActionListener(ignored -> agent.setUp());
        panel.add(upButton);
        final JButton downButton = new JButton("down");
        downButton.addActionListener(ignored -> agent.setDown());
        panel.add(downButton);
        final JButton stopButton = new JButton("stop");
        stopButton.addActionListener(ignored -> {
            agent.stopCounting();
            stopButton.setEnabled(false);
            downButton.setEnabled(false);
            upButton.setEnabled(false);
        });
        panel.add(stopButton);
        this.getContentPane().add(panel);
        this.setVisible(true);

        new Thread(agent).start();
    }

    private final class Agent implements Runnable {
        private volatile boolean stop;
        private int counter;
        private volatile boolean increment = true;

        @Override
        public void run() {
            try {
                while (!this.stop) {
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> ConcurrentGUI.this.display.setText(nextText));
                    this.counter += increment ? 1 : -1;
                    Thread.sleep(100);
                }
            } catch (InvocationTargetException | InterruptedException e) {
                    IO.println("Error in ConcurrentGUI02.Agent.run");
            }
        }

        void setDown() {
            increment = false;
        }

        void setUp() {
            increment = true;
        }

        void stopCounting() {
            this.stop = true;
        }
    }
}
