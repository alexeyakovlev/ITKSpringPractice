package com.yakovlev.itkspringpractice.jsonView;

/**
 * Created by alexi on 18.01.2026
 */

public class Views {
    public interface Public {}
    public interface UserSummary extends Public {}
    public interface UserDetails extends UserSummary {}
    public interface OrderSummary extends Public {}
    public interface OrderDetails extends OrderSummary {}
}