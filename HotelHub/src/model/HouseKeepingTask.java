package model;
import java.time.LocalDateTime;
public final class HouseKeepingTask {
    private final String id;
    private final int roomNumber;
    private final String bookingId;
    private final LocalDateTime createdAt;
    private boolean completed;
    public HouseKeepingTask(String id,int room,String bookingId,LocalDateTime at){
        this.id=id;
        roomNumber=room;
        this.bookingId=bookingId;
        createdAt=at;
    }
    public String id(){
        return id;}
    public int roomNumber(){
        return roomNumber;
    }
    public String bookingId(){
        return bookingId;}
    public LocalDateTime createdAt(){
        return createdAt;}
    public boolean completed(){
        return completed;}
    public void complete(){
        completed=true;} }
