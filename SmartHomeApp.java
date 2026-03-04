import java.util.*;

interface Command {
    void execute();
    void undo();
}


class Light {
    public void on() { System.out.println("Light is ON"); }
    public void off() { System.out.println("Light is OFF"); }
}

class TV {
    public void on() { System.out.println("TV is ON"); }
    public void off() { System.out.println("TV is OFF"); }
}

class AirConditioner {
    public void on() { System.out.println("AC is ON"); }
    public void off() { System.out.println("AC is OFF"); }
}


class LightOnCommand implements Command {
    private Light light;

    public LightOnCommand(Light light) {
        this.light = light;
    }

    public void execute() { light.on(); }

    public void undo() { light.off(); }
}

class LightOffCommand implements Command {
    private Light light;

    public LightOffCommand(Light light) {
        this.light = light;
    }

    public void execute() { light.off(); }

    public void undo() { light.on(); }
}

class TVOnCommand implements Command {
    private TV tv;

    public TVOnCommand(TV tv) {
        this.tv = tv;
    }

    public void execute() { tv.on(); }

    public void undo() { tv.off(); }
}

class ACOnCommand implements Command {
    private AirConditioner ac;

    public ACOnCommand(AirConditioner ac) {
        this.ac = ac;
    }

    public void execute() { ac.on(); }

    public void undo() { ac.off(); }
}


class MacroCommand implements Command {
    private List<Command> commands;

    public MacroCommand(List<Command> commands) {
        this.commands = commands;
    }

    public void execute() {
        System.out.println("Executing Macro Command...");
        for (Command cmd : commands) {
            cmd.execute();
        }
    }

    public void undo() {
        System.out.println("Undoing Macro Command...");
        ListIterator<Command> iterator = commands.listIterator(commands.size());
        while (iterator.hasPrevious()) {
            iterator.previous().undo();
        }
    }
}


class RemoteControl {

    private Map<Integer, Command> slots = new HashMap<>();
    private Stack<Command> history = new Stack<>();
    private Stack<Command> redoStack = new Stack<>();

    public void setCommand(int slot, Command command) {
        slots.put(slot, command);
    }

    public void pressButton(int slot) {
        Command cmd = slots.get(slot);

        if (cmd == null) {
            System.out.println("ERROR: No command assigned to slot " + slot);
            return;
        }

        cmd.execute();
        history.push(cmd);
        redoStack.clear();
    }

    public void undo() {
        if (history.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }

        Command cmd = history.pop();
        cmd.undo();
        redoStack.push(cmd);
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            System.out.println("Nothing to redo.");
            return;
        }

        Command cmd = redoStack.pop();
        cmd.execute();
        history.push(cmd);
    }
}


public class SmartHomeApp {

    public static void main(String[] args) {

        Light light = new Light();
        TV tv = new TV();
        AirConditioner ac = new AirConditioner();

        RemoteControl remote = new RemoteControl();

        remote.setCommand(1, new LightOnCommand(light));
        remote.setCommand(2, new TVOnCommand(tv));
        remote.setCommand(3, new ACOnCommand(ac));

        System.out.println("=== Single Commands ===");
        remote.pressButton(1);
        remote.pressButton(2);
        remote.pressButton(3);

        System.out.println("=== Undo ===");
        remote.undo();

        System.out.println("=== Redo ===");
        remote.redo();

        List<Command> partyCommands = new ArrayList<>();
        partyCommands.add(new LightOnCommand(light));
        partyCommands.add(new TVOnCommand(tv));
        partyCommands.add(new ACOnCommand(ac));

        MacroCommand partyMode = new MacroCommand(partyCommands);

        remote.setCommand(4, partyMode);

        System.out.println("=== Macro Command (Party Mode) ===");
        remote.pressButton(4);

        System.out.println("=== Undo Macro ===");
        remote.undo();
        
        System.out.println("=== Empty Slot Test ===");
        remote.pressButton(10);
    }
}