package command;
import java.util.*;
public final class CommandHistory{
    private final Deque<Command> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    public void execute(Command c){
        c.execute();undo.push(c);
        redo.clear();
    }
    public void undo(){
        if(undo.isEmpty())
            return;
        Command c=undo.peek();
        c.undo();undo.pop();
        redo.push(c);}
    public void redo(){
        if(redo.isEmpty())return;
        Command c=redo.peek();
        c.execute();redo.pop();
        undo.push(c);}
}
