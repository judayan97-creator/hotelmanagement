// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class DatabaseManager {
   private final String URL = "jdbc:mysql://localhost:3306/hotel_db";
   private final String USER = "root";
   private final String PASS = "root";

   public DatabaseManager() {
      try {
         Class.forName("com.mysql.cj.jdbc.Driver");
      } catch (Exception var2) {
         System.out.println("MySQL Driver not found!");
      }

   }

   private Connection connect() throws SQLException {
      return DriverManager.getConnection("jdbc:mysql://localhost:3306/hotel_db", "root", "root");
   }

   public void displayAvailableRooms() {
      System.out.println("\nAvailable Rooms:");
      System.out.printf("%-5s %-10s %-10s %-10s%n", "ID", "Type", "Price", "Available");

      try {
         Connection var1 = this.connect();

         try {
            PreparedStatement var2 = var1.prepareStatement("SELECT * FROM rooms WHERE is_available = TRUE");

            try {
               ResultSet var3 = var2.executeQuery();

               Object var4;
               try {
                  for(; var3.next(); ((Room)var4).displayRoomDetails()) {
                     String var5 = var3.getString("type");
                     if (var5.equalsIgnoreCase("Single")) {
                        var4 = new SingleRoom(var3.getInt(1), var3.getDouble(3), var3.getBoolean(4));
                     } else if (var5.equalsIgnoreCase("Deluxe")) {
                        var4 = new DeluxeRoom(var3.getInt(1), var3.getDouble(3), var3.getBoolean(4));
                     } else {
                        var4 = new SuiteRoom(var3.getInt(1), var3.getDouble(3), var3.getBoolean(4));
                     }
                  }
               } catch (Throwable var9) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                     }
                  }

                  throw var9;
               }

               if (var3 != null) {
                  var3.close();
               }
            } catch (Throwable var10) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var7) {
                     var10.addSuppressed(var7);
                  }
               }

               throw var10;
            }

            if (var2 != null) {
               var2.close();
            }
         } catch (Throwable var11) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var6) {
                  var11.addSuppressed(var6);
               }
            }

            throw var11;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var12) {
         System.out.println("Error fetching rooms: " + var12.getMessage());
      }

   }

   public Room getRoomById(int var1) {
      try {
         Connection var2 = this.connect();

         label116: {
            SingleRoom var13;
            label117: {
               SuiteRoom var6;
               label118: {
                  DeluxeRoom var12;
                  try {
                     PreparedStatement var3 = var2.prepareStatement("SELECT * FROM rooms WHERE room_id = ?");

                     label120: {
                        label121: {
                           label122: {
                              try {
                                 var3.setInt(1, var1);
                                 ResultSet var4 = var3.executeQuery();
                                 if (!var4.next()) {
                                    break label121;
                                 }

                                 String var5 = var4.getString(2);
                                 if (var5.equalsIgnoreCase("Single")) {
                                    var13 = new SingleRoom(var4.getInt(1), var4.getDouble(3), var4.getBoolean(4));
                                    break label122;
                                 }

                                 if (var5.equalsIgnoreCase("Deluxe")) {
                                    var12 = new DeluxeRoom(var4.getInt(1), var4.getDouble(3), var4.getBoolean(4));
                                    break label120;
                                 }

                                 var6 = new SuiteRoom(var4.getInt(1), var4.getDouble(3), var4.getBoolean(4));
                              } catch (Throwable var9) {
                                 if (var3 != null) {
                                    try {
                                       var3.close();
                                    } catch (Throwable var8) {
                                       var9.addSuppressed(var8);
                                    }
                                 }

                                 throw var9;
                              }

                              if (var3 != null) {
                                 var3.close();
                              }
                              break label118;
                           }

                           if (var3 != null) {
                              var3.close();
                           }
                           break label117;
                        }

                        if (var3 != null) {
                           var3.close();
                        }
                        break label116;
                     }

                     if (var3 != null) {
                        var3.close();
                     }
                  } catch (Throwable var10) {
                     if (var2 != null) {
                        try {
                           var2.close();
                        } catch (Throwable var7) {
                           var10.addSuppressed(var7);
                        }
                     }

                     throw var10;
                  }

                  if (var2 != null) {
                     var2.close();
                  }

                  return var12;
               }

               if (var2 != null) {
                  var2.close();
               }

               return var6;
            }

            if (var2 != null) {
               var2.close();
            }

            return var13;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Exception var11) {
         System.out.println("Error fetching room: " + var11.getMessage());
      }

      return null;
   }

   public void addBooking(Booking var1) {
      try {
         Connection var2 = this.connect();

         try {
            String var3 = "INSERT INTO bookings (customer_name, contact, room_id, days, total_amount) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement var4 = var2.prepareStatement(var3);
            var4.setString(1, var1.getCustomerName());
            var4.setString(2, var1.getContact());
            var4.setInt(3, var1.getRoomId());
            var4.setInt(4, var1.getDays());
            var4.setDouble(5, var1.getTotalAmount());
            var4.executeUpdate();
            PreparedStatement var5 = var2.prepareStatement("UPDATE rooms SET is_available = FALSE WHERE room_id = ?");
            var5.setInt(1, var1.getRoomId());
            var5.executeUpdate();
            System.out.println("✅ Booking added successfully!");
         } catch (Throwable var7) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Exception var8) {
         System.out.println("Error saving booking: " + var8.getMessage());
      }

   }

   public void cancelBooking(int var1) {
      try {
         Connection var2 = this.connect();

         try {
            PreparedStatement var3 = var2.prepareStatement("SELECT room_id FROM bookings WHERE booking_id = ?");
            var3.setInt(1, var1);
            ResultSet var4 = var3.executeQuery();
            if (var4.next()) {
               int var5 = var4.getInt(1);
               PreparedStatement var6 = var2.prepareStatement("DELETE FROM bookings WHERE booking_id = ?");
               var6.setInt(1, var1);
               var6.executeUpdate();
               PreparedStatement var7 = var2.prepareStatement("UPDATE rooms SET is_available = TRUE WHERE room_id = ?");
               var7.setInt(1, var5);
               var7.executeUpdate();
               System.out.println("✅ Booking canceled successfully.");
            } else {
               System.out.println("Booking not found!");
            }
         } catch (Throwable var9) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (var2 != null) {
            var2.close();
         }
      } catch (Exception var10) {
         System.out.println("Error canceling booking: " + var10.getMessage());
      }

   }

   public void displayBookings() {
      System.out.println("\nAll Bookings:");
      System.out.printf("%-5s %-15s %-15s %-8s %-8s %-10s%n", "ID", "Name", "Contact", "Room", "Days", "Total");

      try {
         Connection var1 = this.connect();

         try {
            PreparedStatement var2 = var1.prepareStatement("SELECT * FROM bookings");

            try {
               ResultSet var3 = var2.executeQuery();

               try {
                  while(var3.next()) {
                     System.out.printf("%-5d %-15s %-15s %-8d %-8d %-10.2f%n", var3.getInt(1), var3.getString(2), var3.getString(3), var3.getInt(4), var3.getInt(5), var3.getDouble(6));
                  }
               } catch (Throwable var9) {
                  if (var3 != null) {
                     try {
                        var3.close();
                     } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                     }
                  }

                  throw var9;
               }

               if (var3 != null) {
                  var3.close();
               }
            } catch (Throwable var10) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var7) {
                     var10.addSuppressed(var7);
                  }
               }

               throw var10;
            }

            if (var2 != null) {
               var2.close();
            }
         } catch (Throwable var11) {
            if (var1 != null) {
               try {
                  var1.close();
               } catch (Throwable var6) {
                  var11.addSuppressed(var6);
               }
            }

            throw var11;
         }

         if (var1 != null) {
            var1.close();
         }
      } catch (Exception var12) {
         System.out.println("Error fetching bookings: " + var12.getMessage());
      }

   }
}
