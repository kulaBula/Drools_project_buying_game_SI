package org.drools.project.buying.game;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;

import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.definition.type.FactType;
import org.kie.api.event.rule.ObjectDeletedEvent;
import org.kie.api.event.rule.ObjectInsertedEvent;
import org.kie.api.event.rule.ObjectUpdatedEvent;
import org.kie.api.event.rule.RuleRuntimeEventListener;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
public class BuyingGame {

    public static void main(String[] args) {
        KieServices ks = KieServices.Factory.get();
        KieContainer kc = ks.getKieClasspathContainer();

        SwingUtilities.invokeLater(() -> createAndShowGUI(kc));
    }

    private static void createAndShowGUI(KieContainer kc) {
    	JFrame frame = new JFrame("Drools GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton startButton = new JButton("Start");
        startButton.addActionListener(e -> runSession(kc, frame));

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.add(startButton);
        panel.add(centerPanel, BorderLayout.CENTER);

        frame.setContentPane(panel);
        frame.setSize(300, 130);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void runSession(KieContainer kc, JFrame frame) {
        KieSession ksession = kc.newKieSession("BuyingGameKS");
        KieBase kbase = ksession.getKieBase();
        
        final String DRL_PACKAGE = "org.drools.project.buying.game";

        FactType pytanieType = kbase.getFactType(DRL_PACKAGE, "PytanieGUI");
        FactType komunikatType = kbase.getFactType(DRL_PACKAGE, "KomunikatGUI");

        ksession.addEventListener(new RuleRuntimeEventListener() {
            @Override
            public void objectInserted(ObjectInsertedEvent event) {
                Object fact = event.getObject();

                if (pytanieType.getFactClass().isInstance(fact)) {
                    String tresc = (String) pytanieType.get(fact, "tresc");
                    java.util.List<?> opcje = (java.util.List<?>) pytanieType.get(fact, "opcje");

                    String odpowiedz = showSingleChoiceDialog(frame, tresc, opcje);
                    if (odpowiedz != null) {
                        pytanieType.set(fact, "wybranaOpcja", odpowiedz);
                        ksession.update(event.getFactHandle(), fact);
                    }
                } else if (komunikatType.getFactClass().isInstance(fact)) {
                    String tytul = (String) komunikatType.get(fact, "tytul");
                    String tresc = (String) komunikatType.get(fact, "tresc");
                    JOptionPane.showMessageDialog(frame, tresc, tytul, JOptionPane.INFORMATION_MESSAGE);
                }
            }

            @Override
            public void objectUpdated(ObjectUpdatedEvent event) {
            }

            @Override
            public void objectDeleted(ObjectDeletedEvent event) {
            }
        });

        try {
            ksession.fireAllRules();
        } finally {
            ksession.dispose();
        }
    }

    private static String showSingleChoiceDialog(JFrame frame, String question, java.util.List<?> options) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel(question));

        ButtonGroup group = new ButtonGroup();
        java.util.List<JRadioButton> buttons = new java.util.ArrayList<>();

        for (int i = 0; i < options.size(); i++) {
            String label = String.valueOf(options.get(i));
            JRadioButton rb = new JRadioButton(label, i == 0);
            group.add(rb);
            buttons.add(rb);
            panel.add(rb);
        }

        int result = JOptionPane.showConfirmDialog(
            frame,
            panel,
            "",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            for (JRadioButton rb : buttons) {
                if (rb.isSelected()) {
                    return rb.getText();
                }
            }
        }
        return null;
    }
}
