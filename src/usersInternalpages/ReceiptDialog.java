package usersInternalpages;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/**
 * Modal receipt styled like a printed slip: white bordered area, key–value rows,
 * simple barcode, Close and Print actions.
 */
public final class ReceiptDialog extends JDialog {

    private final JPanel receiptPanel;

    public ReceiptDialog(java.awt.Window owner, ReceiptData data) {
        super(owner, "Receipt", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(new Color(240, 240, 240));
        root.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        receiptPanel = buildReceiptPanel(data);
        JScrollPane scroll = new JScrollPane(receiptPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(240, 240, 240));
        root.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        JButton printBtn = new JButton("Print");
        printBtn.addActionListener(e -> printReceipt());
        actions.add(closeBtn);
        actions.add(printBtn);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(360, 420));
        setLocationRelativeTo(owner);
    }

    private JPanel buildReceiptPanel(ReceiptData d) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        panel.setPreferredSize(new Dimension(300, 0));

        Font sans = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        Font sansBold = sans.deriveFont(Font.BOLD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 20, 4, 20);

        JLabel h1 = new JLabel("Motorcycle receipt", SwingConstants.CENTER);
        h1.setFont(sansBold);
        h1.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(h1, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 20, 8, 20);
        JLabel h2 = new JLabel("WELTIC Motorcycle Shop", SwingConstants.CENTER);
        h2.setFont(sans);
        h2.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(h2, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 20, 12, 20);
        JPanel line = new JPanel();
        line.setBackground(Color.BLACK);
        line.setPreferredSize(new Dimension(260, 1));
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(line, gbc);

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(2, 20, 2, 8);

        String[][] rows = {
            {"Transaction ID", String.valueOf(d.transactionId)},
            {"Customer", d.customer},
            {"Motor", d.motor},
            {"Color", d.color.isEmpty() ? "—" : d.color},
            {"Vehicle Type", d.vehicleType},
            {"Quantity", d.quantity},
            {"Transaction date", d.transactionDate},
            {"Payment", d.paymentMethod},
            {"Status", d.status},
            {"Amount paid", d.amountPaid}
        };

        for (String[] row : rows) {
            gbc.gridx = 0;
            gbc.gridy++;
            gbc.weightx = 0;
            JLabel lab = new JLabel(row[0] + ":");
            lab.setFont(sans);
            panel.add(lab, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.anchor = GridBagConstraints.WEST;
            JLabel val = new JLabel(row[1]);
            val.setFont(sans);
            panel.add(val, gbc);
        }

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 20, 4, 20);
        gbc.anchor = GridBagConstraints.CENTER;
        BarcodeStrip barcode = new BarcodeStrip("T" + d.transactionId);
        panel.add(barcode, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 20, 8, 20);
        JLabel codeLabel = new JLabel("T" + d.transactionId, SwingConstants.CENTER);
        codeLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        codeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(codeLabel, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(4, 20, 20, 20);
        JLabel thanks = new JLabel("Thank you for riding with us.", SwingConstants.CENTER);
        thanks.setFont(sans);
        thanks.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(thanks, gbc);

        return panel;
    }

    private void printReceipt() {
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        Printable printable = (graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) {
                return Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics;
            double iw = pageFormat.getImageableWidth();
            double ih = pageFormat.getImageableHeight();
            receiptPanel.setSize(receiptPanel.getPreferredSize());
            receiptPanel.validate();
            int w = Math.max(receiptPanel.getWidth(), 1);
            int h = Math.max(receiptPanel.getHeight(), 1);
            double scale = Math.min(iw / w, ih / h) * 0.95;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            g2.translate((iw - w * scale) / 2, 16);
            g2.scale(scale, scale);
            receiptPanel.paint(g2);
            return Printable.PAGE_EXISTS;
        };
        job.setPrintable(printable, pf);
        try {
            if (job.printDialog()) {
                job.print();
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage(), "Print", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class BarcodeStrip extends JPanel {
        private final String payload;

        BarcodeStrip(String payload) {
            this.payload = payload;
            setOpaque(false);
            setPreferredSize(new Dimension(200, 48));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.setColor(Color.BLACK);
            int hash = Math.max(1, payload.hashCode() & 0x7fffffff);
            int x = 4;
            for (int i = 0; i < 90 && x < w - 4; i++) {
                int thick = ((hash >> (i % 24)) & 1) + 1;
                g.fillRect(x, 2, thick, h - 4);
                x += thick + ((i + payload.length()) % 2);
            }
        }
    }

    public static final class ReceiptData {
        public int transactionId;
        public String customer = "";
        public String motor = "";
        public String color = "";
        public String vehicleType = "";
        public String quantity = "";
        public String transactionDate = "";
        public String paymentMethod = "";
        public String status = "";
        public String amountPaid = "";
    }
}
