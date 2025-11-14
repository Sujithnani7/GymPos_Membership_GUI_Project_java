package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import database.DBConnection;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.*;

/**
 * Payment System - Minimal Professional Design
 * Record payments and generate PDF invoices
 */
public class PaymentSystem extends JPanel {

	// Minimal Color Palette
	private static final Color BG_PRIMARY = new Color(250, 251, 252);
	private static final Color BG_SECONDARY = new Color(255, 255, 255);
	private static final Color ACCENT = new Color(37, 99, 235);
	private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
	private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
	private static final Color BORDER = new Color(229, 231, 235);
	private static final Color SUCCESS = new Color(16, 185, 129);
	private static final Color ERROR = new Color(239, 68, 68);
	private static final Color WARNING = new Color(245, 158, 11);
	private static final Color INFO = new Color(168, 85, 247);

	// Components
	private JTextField searchField, memberNameField, contactField, amountField;
	private JComboBox<String> planCombo, paymentModeCombo;
	private JTextArea remarksArea;
	private JLabel memberIdLabel, currentPlanLabel, expiryLabel, newExpiryLabel;
	private JButton searchBtn, processPaymentBtn, clearBtn, viewHistoryBtn;

	private int selectedMemberId = 0;
	private Map<String, Integer> planMap = new HashMap<>();
	private Map<Integer, Double> planPriceMap = new HashMap<>();
	private Map<Integer, Integer> planDurationMap = new HashMap<>();

	public PaymentSystem() {
		initializeUI();
		loadPlans();
	}

	private void initializeUI() {
		setLayout(new BorderLayout(20, 20));
		setBackground(BG_PRIMARY);
		setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

		// Header
		JPanel header = createHeader();
		add(header, BorderLayout.NORTH);

		// Main content
		JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
		mainPanel.setOpaque(false);

		// Left panel - Member Search
		JPanel leftPanel = createMemberSearchPanel();
		mainPanel.add(leftPanel);

		// Right panel - Payment Form
		JPanel rightPanel = createPaymentFormPanel();
		mainPanel.add(rightPanel);

		add(mainPanel, BorderLayout.CENTER);

		// Bottom - Buttons
		JPanel buttonPanel = createButtonPanel();
		add(buttonPanel, BorderLayout.SOUTH);
	}

	/**
	 * Create Header
	 */
	private JPanel createHeader() {
		JPanel panel = new JPanel(new BorderLayout());
		panel.setOpaque(false);

		JPanel titlePanel = new JPanel();
		titlePanel.setOpaque(false);
		titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

		JLabel title = new JLabel("Payment & Billing");
		title.setFont(new Font("Arial", Font.BOLD, 28));
		title.setForeground(TEXT_PRIMARY);

		JLabel subtitle = new JLabel("Record membership payments and renewals");
		subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
		subtitle.setForeground(TEXT_SECONDARY);

		titlePanel.add(title);
		titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));
		titlePanel.add(subtitle);

		panel.add(titlePanel, BorderLayout.WEST);

		return panel;
	}

	/**
	 * Create Member Search Panel
	 */
	private JPanel createMemberSearchPanel() {
		JPanel card = createCard();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

		JLabel sectionTitle = new JLabel("Search Member");
		sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
		sectionTitle.setForeground(TEXT_PRIMARY);
		sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(sectionTitle);

		card.add(Box.createRigidArea(new Dimension(0, 20)));

		// Search field
		JLabel searchLabel = createFieldLabel("Member ID or Contact Number");
		searchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(searchLabel);
		card.add(Box.createRigidArea(new Dimension(0, 8)));

		JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
		searchPanel.setOpaque(false);
		searchPanel.setMaximumSize(new Dimension(500, 42));

		searchField = createStyledTextField();
		searchBtn = createStyledButton("Search", ACCENT, new Dimension(110, 42));
		searchBtn.addActionListener(e -> searchMember());

		searchPanel.add(searchField, BorderLayout.CENTER);
		searchPanel.add(searchBtn, BorderLayout.EAST);
		card.add(searchPanel);

		card.add(Box.createRigidArea(new Dimension(0, 30)));

		// Member Info Display
		JLabel infoTitle = new JLabel("Member Information");
		infoTitle.setFont(new Font("Arial", Font.BOLD, 16));
		infoTitle.setForeground(TEXT_SECONDARY);
		infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(infoTitle);

		card.add(Box.createRigidArea(new Dimension(0, 15)));

		// Info fields
		memberIdLabel = createInfoLabel("Member ID: Not selected");
		card.add(memberIdLabel);
		card.add(Box.createRigidArea(new Dimension(0, 10)));

		JLabel nameLabel = createFieldLabel("Name");
		nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(nameLabel);
		card.add(Box.createRigidArea(new Dimension(0, 5)));
		memberNameField = createStyledTextField();
		memberNameField.setEditable(false);
		memberNameField.setBackground(BG_PRIMARY);
		card.add(memberNameField);

		card.add(Box.createRigidArea(new Dimension(0, 10)));

		JLabel contactLabel = createFieldLabel("Contact");
		contactLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(contactLabel);
		card.add(Box.createRigidArea(new Dimension(0, 5)));
		contactField = createStyledTextField();
		contactField.setEditable(false);
		contactField.setBackground(BG_PRIMARY);
		card.add(contactField);

		card.add(Box.createRigidArea(new Dimension(0, 15)));

		currentPlanLabel = createInfoLabel("Current Plan: -");
		card.add(currentPlanLabel);
		card.add(Box.createRigidArea(new Dimension(0, 5)));

		expiryLabel = createInfoLabel("Expiry Date: -");
		card.add(expiryLabel);

		card.add(Box.createVerticalGlue());

		return card;
	}

	/**
	 * Create Payment Form Panel
	 */
	private JPanel createPaymentFormPanel() {
		JPanel card = createCard();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

		JLabel sectionTitle = new JLabel("Payment Details");
		sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
		sectionTitle.setForeground(TEXT_PRIMARY);
		sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(sectionTitle);

		card.add(Box.createRigidArea(new Dimension(0, 20)));

		// Plan Selection
		JLabel planLabel = createFieldLabel("Select Membership Plan");
		planLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(planLabel);
		card.add(Box.createRigidArea(new Dimension(0, 8)));

		planCombo = createStyledComboBox(new String[] { "Loading plans..." });
		planCombo.addActionListener(e -> updateAmount());
		card.add(planCombo);

		card.add(Box.createRigidArea(new Dimension(0, 15)));

		// Amount
		JLabel amountLabel = createFieldLabel("Amount (₹)");
		amountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(amountLabel);
		card.add(Box.createRigidArea(new Dimension(0, 8)));

		amountField = createStyledTextField();
		amountField.setEditable(false);
		amountField.setBackground(BG_PRIMARY);
		card.add(amountField);

		card.add(Box.createRigidArea(new Dimension(0, 15)));

		// Payment Mode
		JLabel modeLabel = createFieldLabel("Payment Mode");
		modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(modeLabel);
		card.add(Box.createRigidArea(new Dimension(0, 8)));

		paymentModeCombo = createStyledComboBox(new String[] { "Cash", "Card", "UPI", "Net Banking" });
		card.add(paymentModeCombo);

		card.add(Box.createRigidArea(new Dimension(0, 15)));

		// New Expiry Date
		newExpiryLabel = new JLabel("New Expiry Date: Not calculated");
		newExpiryLabel.setFont(new Font("Arial", Font.BOLD, 13));
		newExpiryLabel.setForeground(SUCCESS);
		newExpiryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(newExpiryLabel);

		card.add(Box.createRigidArea(new Dimension(0, 15)));

		// Remarks
		JLabel remarksLabel = createFieldLabel("Remarks (Optional)");
		remarksLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(remarksLabel);
		card.add(Box.createRigidArea(new Dimension(0, 8)));

		remarksArea = new JTextArea(3, 20);
		remarksArea.setFont(new Font("Arial", Font.PLAIN, 14));
		remarksArea.setForeground(TEXT_PRIMARY);
		remarksArea.setBackground(BG_SECONDARY);
		remarksArea.setCaretColor(TEXT_PRIMARY);
		remarksArea.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER, 1),
				BorderFactory.createEmptyBorder(10, 14, 10, 14)));
		remarksArea.setLineWrap(true);
		remarksArea.setWrapStyleWord(true);

		remarksArea.addFocusListener(new FocusAdapter() {
			public void focusGained(FocusEvent e) {
				remarksArea.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(ACCENT, 2),
					BorderFactory.createEmptyBorder(9, 13, 9, 13)
				));
			}
			public void focusLost(FocusEvent e) {
				remarksArea.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(BORDER, 1),
					BorderFactory.createEmptyBorder(10, 14, 10, 14)
				));
			}
		});

		JScrollPane scrollPane = new JScrollPane(remarksArea);
		scrollPane.setMaximumSize(new Dimension(500, 80));
		scrollPane.setBorder(null);
		card.add(scrollPane);

		card.add(Box.createVerticalGlue());

		return card;
	}

	/**
	 * Create Button Panel
	 */
	private JPanel createButtonPanel() {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
		panel.setOpaque(false);

		processPaymentBtn = createStyledButton("PROCESS PAYMENT", SUCCESS, new Dimension(200, 48));
		processPaymentBtn.setEnabled(false);
		processPaymentBtn.addActionListener(e -> processPayment());

		clearBtn = createStyledButton("Clear Form", new Color(156, 163, 175), new Dimension(150, 48));
		clearBtn.addActionListener(e -> clearForm());

		viewHistoryBtn = createStyledButton("Payment History", INFO, new Dimension(180, 48));
		viewHistoryBtn.addActionListener(e -> viewPaymentHistory());

		panel.add(processPaymentBtn);
		panel.add(clearBtn);
		panel.add(viewHistoryBtn);

		return panel;
	}

	/**
	 * UI Helper Methods
	 */
	private JPanel createCard() {
		JPanel card = new JPanel();
		card.setBackground(BG_SECONDARY);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER, 1),
			BorderFactory.createEmptyBorder(30, 30, 30, 30)
		));
		return card;
	}

	private JLabel createFieldLabel(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font("Arial", Font.PLAIN, 13));
		label.setForeground(TEXT_SECONDARY);
		return label;
	}

	private JLabel createInfoLabel(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font("Arial", Font.PLAIN, 14));
		label.setForeground(TEXT_PRIMARY);
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}

	private JTextField createStyledTextField() {
		JTextField field = new JTextField();
		field.setFont(new Font("Arial", Font.PLAIN, 14));
		field.setForeground(TEXT_PRIMARY);
		field.setBackground(BG_SECONDARY);
		field.setCaretColor(TEXT_PRIMARY);
		field.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER, 1),
				BorderFactory.createEmptyBorder(10, 14, 10, 14)));
		field.setMaximumSize(new Dimension(500, 42));
		
		field.addFocusListener(new FocusAdapter() {
			public void focusGained(FocusEvent e) {
				field.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(ACCENT, 2),
					BorderFactory.createEmptyBorder(9, 13, 9, 13)
				));
			}
			public void focusLost(FocusEvent e) {
				field.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(BORDER, 1),
					BorderFactory.createEmptyBorder(10, 14, 10, 14)
				));
			}
		});
		
		return field;
	}

	private JComboBox<String> createStyledComboBox(String[] items) {
		JComboBox<String> combo = new JComboBox<>(items);
		combo.setFont(new Font("Arial", Font.PLAIN, 14));
		combo.setForeground(TEXT_PRIMARY);
		combo.setBackground(BG_SECONDARY);
		combo.setMaximumSize(new Dimension(500, 42));
		return combo;
	}

	private JButton createStyledButton(String text, Color bgColor, Dimension size) {
		JButton button = new JButton(text);
		button.setFont(new Font("Arial", Font.BOLD, 13));
		button.setForeground(Color.WHITE);
		button.setBackground(bgColor);
		button.setPreferredSize(size);
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));

		button.addMouseListener(new MouseAdapter() {
			public void mouseEntered(MouseEvent e) {
				if (button.isEnabled())
					button.setBackground(bgColor.darker());
			}
			public void mouseExited(MouseEvent e) {
				button.setBackground(bgColor);
			}
		});

		return button;
	}

	/**
	 * Load Plans from Database
	 */
	private void loadPlans() {
		Connection conn = DBConnection.getConnection();
		if (conn == null)
			return;

		try {
			Statement stmt = conn.createStatement();
			ResultSet rs = stmt.executeQuery("SELECT plan_id, plan_name, duration_months, price FROM plans");

			planCombo.removeAllItems();
			planCombo.addItem("-- Select Plan --");

			while (rs.next()) {
				int planId = rs.getInt("plan_id");
				String planName = rs.getString("plan_name");
				double price = rs.getDouble("price");
				int duration = rs.getInt("duration_months");

				planMap.put(planName, planId);
				planPriceMap.put(planId, price);
				planDurationMap.put(planId, duration);
				planCombo.addItem(planName);
			}

			rs.close();
			stmt.close();

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Search Member
	 */
	private void searchMember() {
		String searchText = searchField.getText().trim();
		if (searchText.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter Member ID or Contact!", "Input Required",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		Connection conn = DBConnection.getConnection();
		if (conn == null)
			return;

		try {
			String query = "SELECT m.member_id, m.name, m.contact, p.plan_name, m.expiry_date "
					+ "FROM members m LEFT JOIN plans p ON m.plan_id = p.plan_id "
					+ "WHERE m.member_id = ? OR m.contact = ?";

			PreparedStatement pstmt = conn.prepareStatement(query);

			try {
				int memberId = Integer.parseInt(searchText);
				pstmt.setInt(1, memberId);
				pstmt.setString(2, searchText);
			} catch (NumberFormatException e) {
				pstmt.setInt(1, 0);
				pstmt.setString(2, searchText);
			}

			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				selectedMemberId = rs.getInt("member_id");
				String name = rs.getString("name");
				String contact = rs.getString("contact");
				String plan = rs.getString("plan_name");
				Date expiry = rs.getDate("expiry_date");

				memberIdLabel.setText("Member ID: " + selectedMemberId);
				memberNameField.setText(name);
				contactField.setText(contact);
				currentPlanLabel.setText("Current Plan: " + (plan != null ? plan : "None"));
				expiryLabel.setText("Expiry Date: "
						+ (expiry != null ? new SimpleDateFormat("dd-MMM-yyyy").format(expiry) : "N/A"));

				processPaymentBtn.setEnabled(true);

				JOptionPane.showMessageDialog(this, "Member found!", "Success", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "Member not found!", "Not Found", JOptionPane.ERROR_MESSAGE);
				clearForm();
			}

			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Update Amount based on selected plan
	 */
	private void updateAmount() {
		String selectedPlan = (String) planCombo.getSelectedItem();
		if (selectedPlan == null || selectedPlan.equals("-- Select Plan --")) {
			amountField.setText("");
			newExpiryLabel.setText("New Expiry Date: Not calculated");
			return;
		}

		Integer planId = planMap.get(selectedPlan);
		if (planId != null) {
			Double price = planPriceMap.get(planId);
			Integer duration = planDurationMap.get(planId);

			if (price != null) {
				amountField.setText(String.format("%.2f", price));
			}

			if (duration != null) {
				Calendar cal = Calendar.getInstance();
				cal.add(Calendar.MONTH, duration);
				SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
				newExpiryLabel.setText("New Expiry Date: " + sdf.format(cal.getTime()));
			}
		}
	}

	/**
	 * Process Payment
	 */
	private void processPayment() {
		if (selectedMemberId == 0) {
			JOptionPane.showMessageDialog(this, "Please search and select a member first!", "No Member Selected",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		String selectedPlan = (String) planCombo.getSelectedItem();
		if (selectedPlan == null || selectedPlan.equals("-- Select Plan --")) {
			JOptionPane.showMessageDialog(this, "Please select a plan!", "Plan Required", JOptionPane.WARNING_MESSAGE);
			return;
		}

		processPaymentBtn.setEnabled(false);
		processPaymentBtn.setText("Processing...");

		SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
			String invoicePath = "";

			@Override
			protected Boolean doInBackground() {
				return recordPayment();
			}

			@Override
			protected void done() {
				try {
					boolean success = get();
					if (success) {
						JOptionPane.showMessageDialog(PaymentSystem.this,
								"Payment recorded successfully!\nInvoice saved: " + invoicePath, "Success",
								JOptionPane.INFORMATION_MESSAGE);
						clearForm();
					} else {
						JOptionPane.showMessageDialog(PaymentSystem.this, "Payment failed!", "Error",
								JOptionPane.ERROR_MESSAGE);
					}
				} catch (Exception e) {
					JOptionPane.showMessageDialog(PaymentSystem.this, "Error: " + e.getMessage(), "Error",
							JOptionPane.ERROR_MESSAGE);
				} finally {
					processPaymentBtn.setEnabled(true);
					processPaymentBtn.setText("PROCESS PAYMENT");
				}
			}

			private boolean recordPayment() {
				Connection conn = DBConnection.getConnection();
				if (conn == null)
					return false;

				try {
					String selectedPlan = (String) planCombo.getSelectedItem();
					Integer planId = planMap.get(selectedPlan);
					double amount = Double.parseDouble(amountField.getText());
					String paymentMode = (String) paymentModeCombo.getSelectedItem();
					String remarks = remarksArea.getText().trim();

					// Insert payment record
					String query = "INSERT INTO payments (member_id, plan_id, amount, payment_mode, "
							+ "payment_date, remarks) VALUES (?, ?, ?, ?, SYSDATE, ?)";

					PreparedStatement pstmt = conn.prepareStatement(query, new String[] { "payment_id" });
					pstmt.setInt(1, selectedMemberId);
					pstmt.setInt(2, planId);
					pstmt.setDouble(3, amount);
					pstmt.setString(4, paymentMode);
					pstmt.setString(5, remarks.isEmpty() ? null : remarks);

					int result = pstmt.executeUpdate();

					// Get generated payment ID
					ResultSet rs = pstmt.getGeneratedKeys();
					int paymentId = 0;
					if (rs.next()) {
						paymentId = rs.getInt(1);
					}
					rs.close();
					pstmt.close();

					// Update member's plan and expiry
					Integer duration = planDurationMap.get(planId);
					String updateQuery = "UPDATE members SET plan_id = ?, expiry_date = ADD_MONTHS(SYSDATE, ?), "
							+ "status = 'Active' WHERE member_id = ?";
					PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
					updateStmt.setInt(1, planId);
					updateStmt.setInt(2, duration);
					updateStmt.setInt(3, selectedMemberId);
					updateStmt.executeUpdate();
					updateStmt.close();

					DBConnection.commit();

					// Generate PDF invoice
					if (paymentId > 0) {
						invoicePath = generateInvoice(paymentId, amount, paymentMode, selectedPlan);
					}

					return result > 0;

				} catch (Exception e) {
					e.printStackTrace();
					DBConnection.rollback();
					return false;
				}
			}
		};
		worker.execute();
	}

	/**
	 * Generate PDF Invoice
	 */
	private String generateInvoice(int paymentId, double amount, String paymentMode, String planName) {
		try {
			// Create invoices directory if not exists
			File dir = new File("invoices");
			if (!dir.exists()) {
				dir.mkdir();
			}

			String fileName = "invoices/Invoice_" + paymentId + ".pdf";
			Document document = new Document();
			PdfWriter.getInstance(document, new FileOutputStream(fileName));

			document.open();

			// Define fonts
			com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
					com.itextpdf.text.Font.FontFamily.HELVETICA, 28, com.itextpdf.text.Font.BOLD, 
					new BaseColor(37, 99, 235));
			com.itextpdf.text.Font headingFont = new com.itextpdf.text.Font(
					com.itextpdf.text.Font.FontFamily.HELVETICA, 16, com.itextpdf.text.Font.BOLD, 
					new BaseColor(17, 24, 39));
			com.itextpdf.text.Font normalFont = new com.itextpdf.text.Font(
					com.itextpdf.text.Font.FontFamily.HELVETICA, 11, com.itextpdf.text.Font.NORMAL, 
					new BaseColor(55, 65, 81));
			com.itextpdf.text.Font boldFont = new com.itextpdf.text.Font(
					com.itextpdf.text.Font.FontFamily.HELVETICA, 11, com.itextpdf.text.Font.BOLD, 
					new BaseColor(17, 24, 39));
			com.itextpdf.text.Font smallFont = new com.itextpdf.text.Font(
					com.itextpdf.text.Font.FontFamily.HELVETICA, 9, com.itextpdf.text.Font.NORMAL, 
					BaseColor.GRAY);

			// ========== HEADER WITH LOGO ==========
			com.itextpdf.text.pdf.PdfPTable headerTable = new com.itextpdf.text.pdf.PdfPTable(2);
			headerTable.setWidthPercentage(100);
			headerTable.setWidths(new float[]{1.5f, 3f});

			// Logo cell (left side)
			com.itextpdf.text.pdf.PdfPCell logoCell = new com.itextpdf.text.pdf.PdfPCell();
			logoCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
			logoCell.setPadding(10);
			
			// Try to load logo image - if not found, show placeholder
			try {
				File logoFile = new File("logo.jpeg");
				if (logoFile.exists()) {
					com.itextpdf.text.Image logo = com.itextpdf.text.Image.getInstance("logo.jpeg");
					logo.scaleToFit(80, 80);
					logoCell.addElement(logo);
				} else {
					Paragraph logoPlaceholder = new Paragraph("GYM\nLOGO", 
						new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 
						16, com.itextpdf.text.Font.BOLD, new BaseColor(37, 99, 235)));
					logoPlaceholder.setAlignment(Element.ALIGN_CENTER);
					logoCell.addElement(logoPlaceholder);
				}
			} catch (Exception e) {
				Paragraph logoPlaceholder = new Paragraph("GYM\nLOGO", 
					new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 
					16, com.itextpdf.text.Font.BOLD, new BaseColor(37, 99, 235)));
				logoPlaceholder.setAlignment(Element.ALIGN_CENTER);
				logoCell.addElement(logoPlaceholder);
			}
			headerTable.addCell(logoCell);

			// Gym details cell (right side)
			com.itextpdf.text.pdf.PdfPCell gymDetailsCell = new com.itextpdf.text.pdf.PdfPCell();
			gymDetailsCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
			gymDetailsCell.setPadding(10);
			gymDetailsCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			
			Paragraph gymName = new Paragraph("GYM PRO MANAGER", titleFont);
			gymName.setAlignment(Element.ALIGN_RIGHT);
			gymDetailsCell.addElement(gymName);
			
			Paragraph gymAddress = new Paragraph(
				"123 Fitness Street, Gym Complex\nHyderabad, Telangana - 500001\nPhone: +91 98765 43210\nEmail: info@gympromanager.com", 
				smallFont);
			gymAddress.setAlignment(Element.ALIGN_RIGHT);
			gymAddress.setSpacingBefore(5);
			gymDetailsCell.addElement(gymAddress);
			
			headerTable.addCell(gymDetailsCell);
			document.add(headerTable);

			// Horizontal line
			com.itextpdf.text.pdf.draw.LineSeparator line = new com.itextpdf.text.pdf.draw.LineSeparator();
			line.setLineColor(new BaseColor(229, 231, 235));
			line.setLineWidth(1);
			document.add(new com.itextpdf.text.Chunk(line));
			document.add(new Paragraph("\n"));

			// ========== INVOICE TITLE ==========
			Paragraph invoiceTitle = new Paragraph("PAYMENT INVOICE", headingFont);
			invoiceTitle.setAlignment(Element.ALIGN_CENTER);
			invoiceTitle.setSpacingAfter(20);
			document.add(invoiceTitle);

			// ========== INVOICE INFO TABLE ==========
			com.itextpdf.text.pdf.PdfPTable infoTable = new com.itextpdf.text.pdf.PdfPTable(2);
			infoTable.setWidthPercentage(100);
			infoTable.setWidths(new float[]{1f, 1f});
			infoTable.setSpacingBefore(10);
			infoTable.setSpacingAfter(20);

			// Left column - Invoice details
			com.itextpdf.text.pdf.PdfPCell leftInfoCell = new com.itextpdf.text.pdf.PdfPCell();
			leftInfoCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
			leftInfoCell.setPadding(10);
			leftInfoCell.setBackgroundColor(new BaseColor(250, 251, 252));
			
			leftInfoCell.addElement(new Paragraph("Invoice Number:", boldFont));
			leftInfoCell.addElement(new Paragraph("INV-" + String.format("%06d", paymentId), normalFont));
			leftInfoCell.addElement(new Paragraph(" ", normalFont));
			leftInfoCell.addElement(new Paragraph("Invoice Date:", boldFont));
			leftInfoCell.addElement(new Paragraph(new SimpleDateFormat("dd MMM yyyy").format(new Date()), normalFont));
			leftInfoCell.addElement(new Paragraph(" ", normalFont));
			leftInfoCell.addElement(new Paragraph("Payment Time:", boldFont));
			leftInfoCell.addElement(new Paragraph(new SimpleDateFormat("hh:mm a").format(new Date()), normalFont));
			infoTable.addCell(leftInfoCell);

			// Right column - Member details
			com.itextpdf.text.pdf.PdfPCell rightInfoCell = new com.itextpdf.text.pdf.PdfPCell();
			rightInfoCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
			rightInfoCell.setPadding(10);
			rightInfoCell.setBackgroundColor(new BaseColor(250, 251, 252));
			
			rightInfoCell.addElement(new Paragraph("Member ID:", boldFont));
			rightInfoCell.addElement(new Paragraph("MEM-" + String.format("%04d", selectedMemberId), normalFont));
			rightInfoCell.addElement(new Paragraph(" ", normalFont));
			rightInfoCell.addElement(new Paragraph("Member Name:", boldFont));
			rightInfoCell.addElement(new Paragraph(memberNameField.getText(), normalFont));
			rightInfoCell.addElement(new Paragraph(" ", normalFont));
			rightInfoCell.addElement(new Paragraph("Contact:", boldFont));
			rightInfoCell.addElement(new Paragraph(contactField.getText(), normalFont));
			infoTable.addCell(rightInfoCell);

			document.add(infoTable);

			// ========== PAYMENT DETAILS TABLE ==========
			com.itextpdf.text.pdf.PdfPTable paymentTable = new com.itextpdf.text.pdf.PdfPTable(4);
			paymentTable.setWidthPercentage(100);
			paymentTable.setWidths(new float[]{3f, 1.5f, 1.5f, 2f});
			paymentTable.setSpacingBefore(10);
			paymentTable.setSpacingAfter(20);

			// Table header
			com.itextpdf.text.Font tableHeaderFont = new com.itextpdf.text.Font(
				com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD, 
				BaseColor.WHITE);
			
			String[] headers = {"Description", "Duration", "Mode", "Amount"};
			for (String header : headers) {
				com.itextpdf.text.pdf.PdfPCell headerCell = new com.itextpdf.text.pdf.PdfPCell(
					new Paragraph(header, tableHeaderFont));
				headerCell.setBackgroundColor(new BaseColor(37, 99, 235));
				headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
				headerCell.setPadding(10);
				headerCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
				paymentTable.addCell(headerCell);
			}

			// Table data
			Integer duration = planDurationMap.get(planMap.get(planName));
			String[] rowData = {
				planName + " Membership",
				duration + " Month" + (duration > 1 ? "s" : ""),
				paymentMode,
				"₹ " + String.format("%.2f", amount)
			};

			for (int i = 0; i < rowData.length; i++) {
				com.itextpdf.text.pdf.PdfPCell dataCell = new com.itextpdf.text.pdf.PdfPCell(
					new Paragraph(rowData[i], normalFont));
				dataCell.setHorizontalAlignment(i == 3 ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
				dataCell.setPadding(10);
				dataCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
				dataCell.setBackgroundColor(new BaseColor(250, 251, 252));
				paymentTable.addCell(dataCell);
			}

			document.add(paymentTable);

			// ========== TOTAL SECTION ==========
			com.itextpdf.text.pdf.PdfPTable totalTable = new com.itextpdf.text.pdf.PdfPTable(2);
			totalTable.setWidthPercentage(40);
			totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
			totalTable.setSpacingBefore(10);
			totalTable.setSpacingAfter(30);

			com.itextpdf.text.pdf.PdfPCell totalLabelCell = new com.itextpdf.text.pdf.PdfPCell(
				new Paragraph("TOTAL AMOUNT:", headingFont));
			totalLabelCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
			totalLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			totalLabelCell.setPadding(10);
			totalLabelCell.setBackgroundColor(new BaseColor(37, 99, 235));
			totalTable.addCell(totalLabelCell);

			com.itextpdf.text.pdf.PdfPCell totalAmountCell = new com.itextpdf.text.pdf.PdfPCell(
				new Paragraph("₹ " + String.format("%.2f", amount), 
				new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 
				16, com.itextpdf.text.Font.BOLD, BaseColor.WHITE)));
			totalAmountCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
			totalAmountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			totalAmountCell.setPadding(10);
			totalAmountCell.setBackgroundColor(new BaseColor(37, 99, 235));
			totalTable.addCell(totalAmountCell);

			document.add(totalTable);

			// ========== VALIDITY INFO ==========
			Calendar cal = Calendar.getInstance();
			Integer planDuration = planDurationMap.get(planMap.get(planName));
			cal.add(Calendar.MONTH, planDuration);
			
			com.itextpdf.text.pdf.PdfPTable validityTable = new com.itextpdf.text.pdf.PdfPTable(1);
			validityTable.setWidthPercentage(100);
			validityTable.setSpacingBefore(10);
			validityTable.setSpacingAfter(20);
			
			com.itextpdf.text.pdf.PdfPCell validityCell = new com.itextpdf.text.pdf.PdfPCell();
			validityCell.setBorder(com.itextpdf.text.Rectangle.BOX);
			validityCell.setBorderColor(new BaseColor(16, 185, 129));
			validityCell.setBorderWidth(2);
			validityCell.setPadding(15);
			validityCell.setBackgroundColor(new BaseColor(240, 253, 244));
			
			Paragraph validityText = new Paragraph("Membership Valid Until: " + 
				new SimpleDateFormat("dd MMMM yyyy").format(cal.getTime()),
				new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 
				13, com.itextpdf.text.Font.BOLD, new BaseColor(16, 185, 129)));
			validityText.setAlignment(Element.ALIGN_CENTER);
			validityCell.addElement(validityText);
			validityTable.addCell(validityCell);
			
			document.add(validityTable);

			// ========== FOOTER ==========
			document.add(new Paragraph("\n\n"));
			
			com.itextpdf.text.pdf.draw.LineSeparator footerLine = new com.itextpdf.text.pdf.draw.LineSeparator();
			footerLine.setLineColor(BaseColor.LIGHT_GRAY);
			footerLine.setLineWidth(1);
			document.add(new com.itextpdf.text.Chunk(footerLine));
			
			Paragraph thanks = new Paragraph("\nThank you for choosing Gym Pro Manager!",
				new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 
				14, com.itextpdf.text.Font.BOLD, new BaseColor(37, 99, 235)));
			thanks.setAlignment(Element.ALIGN_CENTER);
			document.add(thanks);

			Paragraph footerNote = new Paragraph(
				"This is a computer-generated invoice. No signature required.\n" +
				"For queries, contact us at info@gympromanager.com | +91 98765 43210\n" +
				"Visit us: www.gympromanager.com",
				smallFont);
			footerNote.setAlignment(Element.ALIGN_CENTER);
			footerNote.setSpacingBefore(10);
			document.add(footerNote);

			document.close();

			return fileName;

		} catch (Exception e) {
			e.printStackTrace();
			return "Error generating invoice";
		}
	}

	/**
	 * View Payment History
	 */
	private void viewPaymentHistory() {
		if (selectedMemberId == 0) {
			JOptionPane.showMessageDialog(this, "Please search and select a member first!", "No Member",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		Connection conn = DBConnection.getConnection();
		if (conn == null)
			return;

		try {
			String query = "SELECT payment_id, amount, payment_mode, payment_date "
					+ "FROM payments WHERE member_id = ? ORDER BY payment_date DESC";
			PreparedStatement pstmt = conn.prepareStatement(query);
			pstmt.setInt(1, selectedMemberId);

			ResultSet rs = pstmt.executeQuery();

			StringBuilder history = new StringBuilder("Payment History:\n\n");
			boolean hasRecords = false;

			while (rs.next()) {
				hasRecords = true;
				history.append(String.format("ID: %d | Amount: ₹%.2f | Mode: %s | Date: %s\n", 
						rs.getInt("payment_id"),
						rs.getDouble("amount"), 
						rs.getString("payment_mode"),
						new SimpleDateFormat("dd-MMM-yyyy").format(rs.getDate("payment_date"))));
			}

			if (!hasRecords) {
				history.append("No payment records found.");
			}

			rs.close();
			pstmt.close();

			JOptionPane.showMessageDialog(this, history.toString(), "Payment History", JOptionPane.INFORMATION_MESSAGE);

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Clear Form
	 */
	private void clearForm() {
		selectedMemberId = 0;
		searchField.setText("");
		memberIdLabel.setText("Member ID: Not selected");
		memberNameField.setText("");
		contactField.setText("");
		currentPlanLabel.setText("Current Plan: -");
		expiryLabel.setText("Expiry Date: -");
		planCombo.setSelectedIndex(0);
		amountField.setText("");
		paymentModeCombo.setSelectedIndex(0);
		remarksArea.setText("");
		newExpiryLabel.setText("New Expiry Date: Not calculated");
		processPaymentBtn.setEnabled(false);
	}
}