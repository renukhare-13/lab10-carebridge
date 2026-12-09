package com.carebridge.ui.labtech;

import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.RequestStatus;
import com.carebridge.model.RequestType;
import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.EquipmentRequest;
import com.carebridge.model.workrequest.WorkRequest;
import com.carebridge.ui.common.RequestListPage;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;
import com.carebridge.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.FlowLayout;
import java.text.ParseException;
import java.util.List;

/** Lab Technician: asks the Lab Admin for supplies (work request inside the lab). */
public class EquipmentRequestPage extends RequestListPage {

    private final JComboBox<String> itemBox = new JComboBox<>(EquipmentRequest.COMMON_ITEMS);
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    private final JTextField reasonField = new JTextField(22);

    public EquipmentRequestPage(UserAccount account, Enterprise enterprise) {
        super("Equipment requests", "Ask the lab admin for supplies. Type any item or pick a common one.",
                account, enterprise);
        itemBox.setEditable(true);

        JButton submit = UIStyle.button("Send request", UIStyle.PRIMARY);
        submit.addActionListener(e -> UIUtil.safely(this, this::submit));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setBorder(BorderFactory.createTitledBorder("New request"));
        form.add(new JLabel("Item"));
        form.add(itemBox);
        form.add(new JLabel("Quantity"));
        form.add(quantitySpinner);
        form.add(new JLabel("Reason"));
        form.add(reasonField);
        form.add(submit);
        addAboveTable(form);

        addAction("Cancel request", UIStyle.DANGER, this::cancel);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findBySender(account.getId(), RequestType.EQUIPMENT);
    }

    /** Work request #4: Lab Technician -> Lab Admin queue. */
    private void submit() throws ValidationException, DataAccessException {
        Object selectedItem = itemBox.getEditor().getItem();
        String item = Validator.requireText(selectedItem == null ? "" : selectedItem.toString(), "Item", 100);
        try {
            quantitySpinner.commitEdit();
        } catch (ParseException e) {
            throw new ValidationException("Quantity must be a number between 1 and 1000.");
        }
        int quantity = (Integer) quantitySpinner.getValue();

        EquipmentRequest request = new EquipmentRequest();
        request.setSenderId(account.getId());
        request.setReceiverId(null); // goes to the Lab Admin queue
        request.setReceiverEnterpriseId(enterprise.getId());
        request.setReceiverRole(RoleType.LAB_ADMIN);
        request.setItemName(item);
        request.setQuantity(quantity);
        request.setMessage(Validator.optionalText(reasonField.getText(), "Reason", 500));
        requestDAO.create(request);

        reasonField.setText("");
        quantitySpinner.setValue(1);
        refresh();
        UIUtil.info(this, "Request for " + quantity + " x " + item + " sent to the lab admin.");
    }

    private void cancel() throws ValidationException, DataAccessException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("Only pending requests can be cancelled.");
        }
        if (UIUtil.confirm(this, "Cancel request #" + request.getId() + "?")) {
            requestDAO.delete(request.getId());
            refresh();
        }
    }
}
