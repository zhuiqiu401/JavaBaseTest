package com.itheima.test.Test.project.Poker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Room
{
    //1.创建牌点数和类型
    String[] size = {"3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A", "2"};
    String[] color = {"♠", "♥", "♣", "♦"};
    //4.生成三位玩家，先创建3个玩家集合，令狐白，令狐冲，令狐紫
    List<Card> lhb = new ArrayList<>();
    List<Card> lhc = new ArrayList<>();
    List<Card> lhz = new ArrayList<>();
    List<Card> bottomCards = new ArrayList<>();
    //2.准备一个54张牌d的List集合准备存放牌
    private List<Card> allCards = new ArrayList<>();

    {
        int point = 0;
        for (String string : size)
        {
            for (String s : color)
            {
                allCards.add(new Card(string, s, point++));
            }
        }
        point++;
        //添加大小王
        allCards.add(new Card("大王", "", point));
        allCards.add(new Card("小王", "", point));
    }

    //3.洗牌
    public void shuffle()
    {
        Collections.shuffle(allCards);
        System.out.println("洗牌结果：" + allCards);
    }

    //5.使用switch语句发牌，留下三张底牌
    public void deal()
    {
        for (int i = 0; i < allCards.size() - 3; i++)
        {
            Card card = allCards.get(i);
            switch (i % 3)
            {
                case 0:
                    lhb.add(card);
                    break;
                case 1:
                    lhc.add(card);
                    break;
                case 2:
                    lhz.add(card);
                    break;
            }
        }
        bottomCards = allCards.subList(allCards.size() - 3, allCards.size());
        System.out.println("底牌：" + bottomCards);
        //System.out.println("令狐白的牌：" + lhb);
        //System.out.println("令狐冲的牌：" + lhc);
        //System.out.println("令狐紫的牌：" + lhz);
    }

    //6.称王，打印称王玩家，把底牌给他
    public void crownKing(int player)
    {
        //使用switch语句判断玩家，1为令狐白，2为令狐冲，3为令狐紫
        switch (player)
        {
            case 1:
                System.out.println("令狐白称王");
                lhb.addAll(bottomCards);
                break;
            case 2:
                System.out.println("令狐冲称王");
                lhc.addAll(bottomCards);
                break;
            case 3:
                System.out.println("令狐紫称王");
                lhz.addAll(bottomCards);
                break;
        }
    }

    //7.排序，先比较点数，然后比较类型，颜色
    public void sort(List<Card> cards)
    {
        cards.sort(Comparator.comparing(Card::getPoint).thenComparing(Card::getSize));
    }

    //对三位玩家排序
    public void sortPlayers()
    {
        sort(lhb);
        sort(lhc);
        sort(lhz);
    }

    //8.打印玩家牌
    public void showPlayers()
    {
        System.out.println("令狐白的牌：" + lhb);
        System.out.println("令狐冲的牌：" + lhc);
        System.out.println("令狐紫的牌：" + lhz);
    }
}
