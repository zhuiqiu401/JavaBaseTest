package com.itheima.test.Test.project.Poker;

public class Game
{
    public static void main(String[] args)
    {
        Room room = new Room();
        room.shuffle();
        room.deal();
        room.crownKing(1);
        room.sortPlayers();
        room.showPlayers();
    }
}
