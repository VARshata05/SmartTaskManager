package com.taskmanager.service;

import com.taskmanager.model.DeadlineTask;
import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class XmlStorageService {

    private static final Logger LOGGER = Logger.getLogger(XmlStorageService.class.getName());
    private static final String FILE_PATH = "tasks.xml";

    // Now accepts both pending and completed lists
    public void saveTasks(List<Task> pendingTasks, List<Task> completedTasks) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("tasks");
            doc.appendChild(root);

            // Save pending tasks
            for (Task task : pendingTasks) {
                root.appendChild(buildTaskElement(doc, task, "pending"));
            }

            // Save completed tasks
            for (Task task : completedTasks) {
                root.appendChild(buildTaskElement(doc, task, "completed"));
            }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(doc), new StreamResult(new File(FILE_PATH)));
            LOGGER.info("Saved " + pendingTasks.size() + " pending, "
                    + completedTasks.size() + " completed tasks.");

        } catch (Exception e) {
            LOGGER.severe("Failed to save tasks: " + e.getMessage());
        }
    }

    private Element buildTaskElement(Document doc, Task task, String status) {
        Element taskElem = doc.createElement("task");
        taskElem.setAttribute("type",   task instanceof DeadlineTask ? "deadline" : "general");
        taskElem.setAttribute("status", status);

        appendElement(doc, taskElem, "title",       task.getTitle());
        appendElement(doc, taskElem, "description", task.getDescription());
        appendElement(doc, taskElem, "priority",    task.getPriority().name());

        if (task instanceof DeadlineTask) {
            DeadlineTask dt = (DeadlineTask) task;
            if (dt.getDeadline() != null) {
                appendElement(doc, taskElem, "deadline", dt.getDeadline().toString());
            }
        }
        return taskElem;
    }

    // Returns pending tasks
    public List<Task> loadPendingTasks() {
        return loadByStatus("pending");
    }

    // Returns completed tasks
    public List<Task> loadCompletedTasks() {
        return loadByStatus("completed");
    }

    private List<Task> loadByStatus(String status) {
        List<Task> result = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            LOGGER.info("No saved tasks file found.");
            return result;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);

            NodeList taskNodes = doc.getElementsByTagName("task");

            for (int i = 0; i < taskNodes.getLength(); i++) {
                Element taskElem = (Element) taskNodes.item(i);

                // Only load tasks matching the requested status
                String taskStatus = taskElem.getAttribute("status");
                if (!status.equals(taskStatus)) continue;

                String title       = getText(taskElem, "title");
                String description = getText(taskElem, "description");
                String priorityStr = getText(taskElem, "priority");
                String type        = taskElem.getAttribute("type");

                Priority priority = Priority.valueOf(priorityStr);

                Task task;
                if ("deadline".equals(type)) {
                    String deadlineStr = getText(taskElem, "deadline");
                    LocalDate deadline = deadlineStr.isEmpty() ? null : LocalDate.parse(deadlineStr);
                    task = new DeadlineTask(title, description, priority, deadline);
                } else {
                    task = new Task(title, description, priority);
                }

                if ("completed".equals(status)) {
                    task.setCompleted(true);
                }

                result.add(task);
            }

            LOGGER.info("Loaded " + result.size() + " " + status + " tasks.");

        } catch (Exception e) {
            LOGGER.severe("Failed to load tasks: " + e.getMessage());
        }

        return result;
    }

    private void appendElement(Document doc, Element parent, String tag, String value) {
        Element elem = doc.createElement(tag);
        elem.setTextContent(value != null ? value : "");
        parent.appendChild(elem);
    }

    private String getText(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list.getLength() == 0) return "";
        return list.item(0).getTextContent().trim();
    }
}