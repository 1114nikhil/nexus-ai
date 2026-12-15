import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { KnowledgeService } from '../../core/services/knowledge-service';

@Component({
  imports: [CommonModule,ReactiveFormsModule],
  standalone:true,
  selector: 'app-knowledge',
  styleUrl: './knowledge.scss',
  templateUrl: './knowledge.html',
})
export class Knowledge {
  private knowledgeService = inject(KnowledgeService);

  isUploading =signal(false);
  uploadStatus=signal<string|null>(null);

  questionControl = new FormControl('');

  chatHistory= signal<{role:'user'|'ai',text:string,source?:any[]}[]>([]);
  isAsking=signal(false);

  onFileSelected(files: FileList | null){
    if (!files || files.length === 0) return;
      const file = files[0];
    if(file){
      this.isUploading.set(true);
      this.uploadStatus.set('Uploading and processing PDF...');

      this.knowledgeService.uploadDocument(file).subscribe({
        next:(res)=>{
          this.uploadStatus.set(`Success! Processed ${res.chunks} chunks from ${file.name}`)
          this.isUploading.set(false);
        },
        error:(err)=>{
          this.uploadStatus.set('Failed to upload. Is the backend running?')
          this.isUploading.set(false);
        }
      });
    }
  }
  sendQuestion(){
  const q= this.questionControl.value?.trim();
  if(!q) return;

  this.chatHistory.update(histroy =>[...histroy,{role:'user',text:q}]);
  this.questionControl.reset();
  this.isAsking.set(true);

  this.knowledgeService.askQuestion(q).subscribe({
    next:(res)=>{
      this.chatHistory.update(histroy=>[...histroy,{role:'ai',text:res.answer,source:res.source}]);
      this.isAsking.set(false);
    },error:(err)=>{
      this.chatHistory.update(histroy=>[...histroy,{role:'ai',text:'Sorry, I encountered an error connecting to the AI.'}]);
    }
  });
  this.isAsking.set(true);

}
}

