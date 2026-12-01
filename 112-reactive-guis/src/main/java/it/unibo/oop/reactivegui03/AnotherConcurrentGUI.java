package it.unibo.oop.reactivegui03;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;
import java.util.function.Consumer;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/*
 * Realizzare una classe AnotherConcurrentGUI con costruttore privo di argomenti,
 * che aggiunga all'esercizio precedente la seguente funzionalità:
 * - dopo 10 secondi dalla partenza dell'applicazione, i pulsanti si disabilitino
 *   e il conteggio si fermi comunque.
 *   - fare attenzione a non creare corse critiche
 *
 * Suggerimenti:
 * - si usi un ulteriore agente.
 * - si rifattorizzi se necessario/utile la struttura della soluzione
 */

/**
 * Third experiment with reactive gui.
 */
public final class AnotherConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final int TIMEOUT_SECONDS = 10_000;
    private final JLabel display = new JLabel();
    
    /**
     * Creates the Frame (and display it) of AnotherConcurrentGUI.
     */
    public AnotherConcurrentGUI() {
        super();
        final JPanel panel = new JPanel();
        final UpdateLabelAgent agent = new UpdateLabelAgent();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(display);
        final JButton upButton = new JButton("up");
        upButton.addActionListener(ignored -> agent.setUp());
        panel.add(upButton);
        final JButton downButton = new JButton("down");
        downButton.addActionListener(ignored -> agent.setDown());
        panel.add(downButton);
        final JButton stopButton = new JButton("stop");
        stopButton.addActionListener(ignored -> this.stopCountingFunction());
        panel.add(stopButton);
        this.getContentPane().add(panel);
        this.setVisible(true);

        ;

        new Thread(agent).start();
        new Thread(() -> {
            try {
                Thread.sleep(TIMEOUT_SECONDS);
                this.stopCountingFunction();
            } catch (final InterruptedException e) {
                IO.println("Error in ConcurrentGUI02.Agent.run");
            }
        }).start();
    }

    

    private final class UpdateLabelAgent implements Runnable {
        private volatile boolean stop;
        private int counter;
        private volatile boolean increment = true;

        @Override
        public void run() {
            try {
                while (!this.stop) {
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> AnotherConcurrentGUI.this.display.setText(nextText));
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
