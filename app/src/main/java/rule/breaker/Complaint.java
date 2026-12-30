package rule.breaker;

public class Complaint {


    public String uid;
    public String name;
    public String email;
    public String complaint;
    public String date;
    public String rule;
    public String reward;
    public String description;
    public String img;
    public String emergency;


    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getComplaint() {
        return complaint;
    }

    public void setComplaint(String complaint) {
        this.complaint = complaint;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getRule() {
        return rule;
    }

    public void setRule(String rule) {
        this.rule = rule;
    }

    public String getReward() {
        return reward;
    }

    public void setReward(String reward) {
        this.reward = reward;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getEmergency() {
        return emergency;
    }

    public void setEmergency(String emergency) {
        this.emergency = emergency;
    }


    @Override
    public String toString() {
        return "Complaint{" +
                "uid='" + uid + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", complaint='" + complaint + '\'' +
                ", date='" + date + '\'' +
                ", rule='" + rule + '\'' +
                ", reward='" + reward + '\'' +
                ", description='" + description + '\'' +
                ", img='" + img + '\'' +
                ", emergency='" + emergency + '\'' +
                '}';
    }
}


