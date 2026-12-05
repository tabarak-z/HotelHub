package command;
public abstract class ActionCommand implements Command{
    protected final Runnable action,reverse;protected ActionCommand(Runnable a,Runnable r){
        action=a;reverse=r;}
    public void execute(){
        action.run();}
    public void undo(){
        reverse.run();}}
