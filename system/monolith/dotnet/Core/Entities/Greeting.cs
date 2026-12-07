using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace MyCompany.MyGreeter.Monolith.Core.Entities;

/// <summary>One greeting served: who was greeted (JSONPlaceholder user id and name) and when.</summary>
[Table("greetings")]
public class Greeting
{
    [Key]
    [DatabaseGenerated(DatabaseGeneratedOption.Identity)]
    [Column("id")]
    public long Id { get; set; }

    [Column("user_id")]
    public long UserId { get; set; }

    [Required]
    [MaxLength(255)]
    [Column("user_name")]
    public string UserName { get; set; } = null!;

    [Column("greeted_at", TypeName = "timestamp with time zone")]
    public DateTime GreetedAt { get; set; }

    public Greeting()
    {
    }

    public Greeting(long userId, string userName, DateTime greetedAt)
    {
        UserId = userId;
        UserName = userName;
        GreetedAt = greetedAt;
    }
}
