package com.itheima.test.Test.project.Poker;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card
{
    String size;
    String color;
    int point;

    @Override
    public String toString()
    {
        return color + size;
    }
}
