package org.graalvm.vm.trcview.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.WindowConstants;

import org.graalvm.vm.trcview.net.TraceAnalyzer;

@SuppressWarnings("serial")
public class PreferencesDialog extends JDialog {
    private TraceAnalyzer trc;
    private JSpinner stringTerminator;

    private volatile boolean bypassEvents = false;

    public PreferencesDialog(MainWindow owner) {
        super(owner, "Preferences...", false);
        setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);

        setLayout(new BorderLayout());

        stringTerminator = new JSpinner(new SpinnerNumberModel(0, 0, 255, 1));
        stringTerminator.addChangeListener(e -> {
            int value = (int) stringTerminator.getValue();
            if (!bypassEvents && trc != null) {
                trc.setStringTerminator((byte) value);
            }
        });

        JPanel options = new JPanel(new LabeledPairLayout());
        options.add(LabeledPairLayout.LABEL, new JLabel("String Terminator"));
        options.add(LabeledPairLayout.COMPONENT, stringTerminator);
        options.setBorder(BorderFactory.createTitledBorder("Project Options"));

        add(BorderLayout.CENTER, options);

        JPanel south = new JPanel(new FlowLayout());
        JButton close = new JButton("Close");

        close.addActionListener(e -> {
            setVisible(false);
        });
        south.add(close);

        add(BorderLayout.SOUTH, south);

        getRootPane().setDefaultButton(close);

        setSize(400, 300);
        setLocationRelativeTo(null);
    }

    public void setTraceAnalyzer(TraceAnalyzer trc) {
        this.trc = trc;
        try {
            bypassEvents = true;
            stringTerminator.setValue(Byte.toUnsignedInt(trc.getStringTerminator()));
        } finally {
            bypassEvents = false;
        }
    }
}
